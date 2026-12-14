package com.salesagent.service;

import com.salesagent.entity.Opportunity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SalesAnalyticsService {
    List<Opportunity> getAllOpportunities();

    List<Opportunity> getOverdueOpportunities(LocalDate referenceDate);

    Map<String, BigDecimal> getOwnerTargetProgress(LocalDate referenceDate);

    Opportunity getOpportunityById(String recordId);

    void updateFollowUpDate(String recordId, LocalDate newDate);
}
