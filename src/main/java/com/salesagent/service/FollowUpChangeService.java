package com.salesagent.service;

import com.salesagent.entity.FollowUpChange;

import java.time.LocalDate;
import java.util.List;

public interface FollowUpChangeService {
    FollowUpChange createProposal(
            String recordId,
            LocalDate proposedDate
    );

    FollowUpChange makeDecision(
            String changeId,
            boolean approved
    );

    List<FollowUpChange> getAllProposals();

}
