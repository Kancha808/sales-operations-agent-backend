
package com.salesagent;

import com.salesagent.entity.Opportunity;
import com.salesagent.service.SalesAnalyticsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SalesAnalyticsServiceTest {

    @Autowired
    private SalesAnalyticsService salesAnalyticsService;

    @Test
    void shouldReturnAllOpportunities() {

        List<Opportunity> opportunities =
                salesAnalyticsService.getAllOpportunities();

        assertNotNull(opportunities);
        assertEquals(24, opportunities.size());
    }

    @Test
    void shouldReturnTwelveOverdueOpportunities() {

        LocalDate referenceDate =
                LocalDate.of(2026, 12, 11);

        List<Opportunity> overdue =
                salesAnalyticsService.getOverdueOpportunities(
                        referenceDate
                );

        assertEquals(12, overdue.size());
    }

    @Test
    void shouldNotIncludeOpportunityWithMissingFollowUpDate() {

        LocalDate referenceDate =
                LocalDate.of(2026, 12, 11);

        List<Opportunity> overdue =
                salesAnalyticsService.getOverdueOpportunities(
                        referenceDate
                );

        boolean containsD1001 = overdue.stream()
                .anyMatch(op ->
                        "D-1001".equals(op.getRecordId())
                );

        assertFalse(containsD1001);
    }

    @Test
    void shouldFindOpportunityByRecordId() {

        Opportunity opportunity =
                salesAnalyticsService.getOpportunityById("D-1002");

        assertNotNull(opportunity);
        assertEquals("D-1002", opportunity.getRecordId());
        assertEquals(
                "Northfield Agri Traders",
                opportunity.getCustomerName()
        );
    }
}
