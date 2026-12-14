
package com.salesagent;


import com.salesagent.entity.FollowUpChange;
import com.salesagent.exception.ConflictException;
import com.salesagent.exception.ResourceNotFoundException;
import com.salesagent.service.FollowUpChangeService;
import com.salesagent.service.SalesAnalyticsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FollowUpChangeServiceTest {

    @Autowired
    private FollowUpChangeService followUpChangeService;

    @Autowired
    private SalesAnalyticsService salesAnalyticsService;

    @Test
    void shouldCreatePendingProposal() {

        FollowUpChange proposal =
                followUpChangeService.createProposal(
                        "D-1002",
                        LocalDate.of(2027, 1, 10)
                );

        assertNotNull(proposal.getChangeId());
        assertEquals("D-1002", proposal.getRecordId());
        assertEquals("PENDING", proposal.getStatus());
        assertEquals(
                LocalDate.of(2027, 1, 10),
                proposal.getProposedDate()
        );
    }

    @Test
    void shouldApproveProposalAndUpdateDate() {

        FollowUpChange proposal =
                followUpChangeService.createProposal(
                        "D-1004",
                        LocalDate.of(2027, 1, 15)
                );

        FollowUpChange result =
                followUpChangeService.makeDecision(
                        proposal.getChangeId(),
                        true
                );

        assertEquals("APPROVED", result.getStatus());

        assertEquals(
                LocalDate.of(2027, 1, 15),
                salesAnalyticsService
                        .getOpportunityById("D-1004")
                        .getNextFollowUpDate()
        );
    }

    @Test
    void shouldRejectProposalWithoutUpdatingDate() {

        LocalDate originalDate =
                salesAnalyticsService
                        .getOpportunityById("D-1005")
                        .getNextFollowUpDate();

        FollowUpChange proposal =
                followUpChangeService.createProposal(
                        "D-1005",
                        LocalDate.of(2027, 1, 20)
                );

        FollowUpChange result =
                followUpChangeService.makeDecision(
                        proposal.getChangeId(),
                        false
                );

        assertEquals("REJECTED", result.getStatus());

        assertEquals(
                originalDate,
                salesAnalyticsService
                        .getOpportunityById("D-1005")
                        .getNextFollowUpDate()
        );
    }

    @Test
    void shouldNotAllowSecondDecision() {

        FollowUpChange proposal =
                followUpChangeService.createProposal(
                        "D-1007",
                        LocalDate.of(2027, 1, 25)
                );

        followUpChangeService.makeDecision(
                proposal.getChangeId(),
                false
        );

        assertThrows(
                ConflictException.class,
                () -> followUpChangeService.makeDecision(
                        proposal.getChangeId(),
                        true
                )
        );
    }

    @Test
    void shouldRejectInvalidRecordId() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> followUpChangeService.createProposal(
                        "D-9999",
                        LocalDate.of(2027, 1, 10)
                )
        );
    }

    @Test
    void shouldRejectSameFollowUpDate() {

        LocalDate currentDate =
                salesAnalyticsService
                        .getOpportunityById("D-1010")
                        .getNextFollowUpDate();

        assertThrows(
                IllegalArgumentException.class,
                () -> followUpChangeService.createProposal(
                        "D-1010",
                        currentDate
                )
        );
    }


}
