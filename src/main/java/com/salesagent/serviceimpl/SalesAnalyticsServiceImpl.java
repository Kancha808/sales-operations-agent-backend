package com.salesagent.serviceimpl;

import com.salesagent.entity.Opportunity;
import com.salesagent.service.CsvDataService;
import com.salesagent.service.SalesAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.RoundingMode;

@Service
public class SalesAnalyticsServiceImpl implements SalesAnalyticsService {

    @Autowired
    private CsvDataService csvDataService;

    private List<Opportunity> opportunities;

    @Override
    public List<Opportunity> getAllOpportunities() {
        if (opportunities == null) {
            opportunities = csvDataService.loadOpportunities();
        }

        return opportunities;
    }

    @Override
    public List<Opportunity> getOverdueOpportunities(
            LocalDate referenceDate) {

        return getAllOpportunities().stream()
                .filter(opportunity ->
                        opportunity.getDealStage() != null
                                && !opportunity.getDealStage()
                                .equalsIgnoreCase("Won")
                                && !opportunity.getDealStage()
                                .equalsIgnoreCase("Lost"))
                .filter(opportunity ->
                        opportunity.getNextFollowUpDate() != null)
                .filter(opportunity ->
                        opportunity.getNextFollowUpDate()
                                .isBefore(referenceDate))
                .toList();
    }

    @Override
    public Map<String, BigDecimal> getOwnerTargetProgress(
            LocalDate referenceDate) {

        List<Opportunity> opportunities = getAllOpportunities();

        YearMonth requestedMonth = YearMonth.from(referenceDate);

        Map<String, BigDecimal> ownerTargets = new LinkedHashMap<>();
        Map<String, BigDecimal> ownerWins = new LinkedHashMap<>();

        for (Opportunity opportunity : opportunities) {

            String ownerName = opportunity.getOwnerName();

            if (ownerName == null || ownerName.isBlank()) {
                continue;
            }

            // Read each owner's monthly target only once.
            if (requestedMonth.toString().equals(
                    opportunity.getTargetMonth())
                    && opportunity.getMonthlyTargetInr() != null
                    && opportunity.getMonthlyTargetInr()
                    .compareTo(BigDecimal.ZERO) > 0) {

                ownerTargets.putIfAbsent(
                        ownerName,
                        opportunity.getMonthlyTargetInr()
                );
            }

            // Count only Won opportunities in the requested month.
            if ("Won".equalsIgnoreCase(opportunity.getDealStage())
                    && opportunity.getLastInteractionDate() != null
                    && YearMonth.from(
                            opportunity.getLastInteractionDate())
                    .equals(requestedMonth)
                    && !opportunity.getLastInteractionDate()
                    .isAfter(referenceDate)
                    && opportunity.getDealValueInr() != null
                    && opportunity.getDealValueInr()
                    .compareTo(BigDecimal.ZERO) >= 0) {

                ownerWins.merge(
                        ownerName,
                        opportunity.getDealValueInr(),
                        BigDecimal::add
                );
            }
        }

        Map<String, BigDecimal> progress = new LinkedHashMap<>();

        for (Map.Entry<String, BigDecimal> entry
                : ownerTargets.entrySet()) {

            String ownerName = entry.getKey();
            BigDecimal target = entry.getValue();

            BigDecimal achieved = ownerWins.getOrDefault(
                    ownerName,
                    BigDecimal.ZERO
            );

            BigDecimal percentage = achieved
                    .multiply(BigDecimal.valueOf(100))
                    .divide(target, 2, RoundingMode.HALF_UP);

            progress.put(ownerName, percentage);
        }

        return progress;
    }

    @Override
    public Opportunity getOpportunityById(String recordId) {

        return getAllOpportunities().stream()
                .filter(opportunity ->
                        opportunity.getRecordId() != null
                                && opportunity.getRecordId()
                                .equalsIgnoreCase(recordId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void updateFollowUpDate(String recordId, LocalDate newDate) {

        Opportunity opportunity = getOpportunityById(recordId);

        if (opportunity == null) {
            throw new IllegalArgumentException(
                    "Opportunity not found: " + recordId);
        }

        opportunity.setNextFollowUpDate(newDate);
    }

}
