package com.salesagent.serviceimpl;


import com.salesagent.entity.FollowUpChange;
import com.salesagent.entity.Opportunity;
import com.salesagent.exception.ConflictException;
import com.salesagent.exception.ResourceNotFoundException;
import com.salesagent.service.FollowUpChangeService;
import com.salesagent.service.SalesAnalyticsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FollowUpChangeServiceImpl
        implements FollowUpChangeService {

    @Autowired
    private SalesAnalyticsService salesAnalyticsService;

    private final Map<String, FollowUpChange> proposals =
            new ConcurrentHashMap<>();
    @Override
    public FollowUpChange createProposal(
            String recordId,
            LocalDate proposedDate) {

        Opportunity opportunity =
                salesAnalyticsService.getOpportunityById(recordId);

        if (opportunity == null) {
            throw new ResourceNotFoundException(
                    "Opportunity not found: " + recordId);
        }

        if ("Won".equalsIgnoreCase(opportunity.getDealStage())
                || "Lost".equalsIgnoreCase(opportunity.getDealStage())) {

            throw new IllegalArgumentException(
                    "Cannot change follow-up date for a closed opportunity");
        }

        if (proposedDate == null) {
            throw new IllegalArgumentException(
                    "Proposed date is required");
        }

        LocalDate oldDate = opportunity.getNextFollowUpDate();

        if (proposedDate.equals(oldDate)) {
            throw new IllegalArgumentException(
                    "Proposed date is same as existing date");
        }

        FollowUpChange proposal = new FollowUpChange();

        proposal.setChangeId(UUID.randomUUID().toString());
        proposal.setRecordId(recordId);
        proposal.setCustomerName(opportunity.getCustomerName());
        proposal.setOldDate(oldDate);
        proposal.setProposedDate(proposedDate);
        proposal.setStatus("PENDING");
        proposal.setMessage(
                "Proposal created. No follow-up date has been changed yet.");

        proposals.put(proposal.getChangeId(), proposal);

        return proposal;
    }
    // If it has a repository field, e.g. private FollowUpChangeRepository repo;
    @Override
    public List<FollowUpChange> getAllProposals() {
        return new ArrayList<>(proposals.values());
    }

    @Override
    public synchronized FollowUpChange makeDecision(
            String changeId,
            boolean approved) {

        FollowUpChange proposal = proposals.get(changeId);

        if (proposal == null) {
            throw new ResourceNotFoundException(
                    "Proposal not found: " + changeId);
        }

        if (!"PENDING".equals(proposal.getStatus())) {
            throw new ConflictException(
                    "This proposal has already been processed");
        }

        if (approved) {

            Opportunity opportunity =
                    salesAnalyticsService.getOpportunityById(
                            proposal.getRecordId());

            if (opportunity == null) {
                throw new ResourceNotFoundException(
                        "Opportunity no longer exists");
            }

            if (!java.util.Objects.equals(
                    opportunity.getNextFollowUpDate(),
                    proposal.getOldDate())) {

                throw new ConflictException(
                        "Original follow-up date has changed. "
                                + "Create a new proposal.");
            }

            salesAnalyticsService.updateFollowUpDate(
                    proposal.getRecordId(),
                    proposal.getProposedDate()
            );

            proposal.setStatus("APPROVED");
            proposal.setMessage(
                    "Proposal approved. Follow-up date updated successfully.");

        } else {

            proposal.setStatus("REJECTED");
            proposal.setMessage(
                    "Proposal rejected. Original follow-up date remains unchanged.");
        }

        proposals.put(changeId, proposal);

        return proposal;
    }
}

