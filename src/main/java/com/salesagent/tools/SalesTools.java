
package com.salesagent.tools;

import com.salesagent.entity.Opportunity;
import com.salesagent.service.PlaybookService;
import com.salesagent.service.SalesAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class SalesTools {


    @Autowired
    private PlaybookService playbookService;

    @Autowired
    private SalesAnalyticsService salesAnalyticsService;

    public List<Opportunity> getAllOpportunities() {
        return salesAnalyticsService.getAllOpportunities();
    }

    public List<Opportunity> getOverdueOpportunities(LocalDate date) {
        return salesAnalyticsService.getOverdueOpportunities(date);
    }

    public Map<String, BigDecimal> getOwnerTargetProgress(LocalDate date) {
        return salesAnalyticsService.getOwnerTargetProgress(date);
    }

    public Opportunity getOpportunityById(String recordId) {
        return salesAnalyticsService.getOpportunityById(recordId);
    }

    public String getPlaybookSection(String sectionNumber) {
        return playbookService.getSection(sectionNumber);
    }

    public String getFullPlaybook() {
        return playbookService.getFullPlaybook();
    }
}
