package com.salesagent.controller;

import java.util.List;
import com.salesagent.dto.FollowUpChangeRequest;
import com.salesagent.dto.FollowUpDecisionRequest;
import com.salesagent.entity.FollowUpChange;
import com.salesagent.service.FollowUpChangeService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/follow-ups")
public class FollowUpChangeController {

    @Autowired
    private FollowUpChangeService followUpChangeService;

    @PostMapping("/proposals")
    public ResponseEntity<FollowUpChange> createProposal(
            @Valid @RequestBody FollowUpChangeRequest request) {

        try {
            FollowUpChange proposal =
                    followUpChangeService.createProposal(
                            request.getRecordId(),
                            request.getProposedDate()
                    );

            return ResponseEntity.ok(proposal);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }
    // Create proposal
//    @PostMapping("/proposals")
//    public ResponseEntity<FollowUpChange> createProposal(
//            @Valid @RequestBody FollowUpChangeRequest request) {
//
//        FollowUpChange proposal =
//                followUpChangeService.createProposal(
//                        request.getRecordId(),
//                        request.getProposedDate()
//                );
//
//        return ResponseEntity.ok(proposal);
//    }

    // Approve or reject proposal
    @PostMapping("/proposals/{changeId}/decision")
    public ResponseEntity<FollowUpChange> makeDecision(
            @PathVariable String changeId,
            @Valid @RequestBody FollowUpDecisionRequest request) {

        FollowUpChange result =
                followUpChangeService.makeDecision(
                        changeId,
                        request.getApproved()
                );

        return ResponseEntity.ok(result);
    }
    @GetMapping("/proposals")
    public ResponseEntity<List<FollowUpChange>> getProposals() {
        return ResponseEntity.ok(followUpChangeService.getAllProposals());
    }
}
