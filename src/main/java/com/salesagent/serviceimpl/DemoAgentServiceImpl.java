package com.salesagent.serviceimpl;

import com.salesagent.entity.Opportunity;
import com.salesagent.service.AgentService;
import com.salesagent.tools.SalesTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DemoAgentServiceImpl implements AgentService {

    @Autowired
    private SalesTools salesTools;

    @Value("${app.sales.reference-date:2026-12-11}")
    private String configuredReferenceDate;

    private LocalDate getReferenceDate() {
        return LocalDate.parse(configuredReferenceDate);
    }

    @Override
    public String askQuestion(String question) {

        if (question == null || question.isBlank()) {
            return "Please enter a sales-related question.";
        }

        String normalizedQuestion = question.toLowerCase().trim();

        // 1. Check whether the question contains an opportunity ID.
        Matcher matcher = Pattern.compile(
                "(?i)\\bD-\\d{4}\\b"
        ).matcher(question);

        if (matcher.find()) {
            return getOpportunityDetails(matcher.group().toUpperCase());
        }

        // 2. Check for overdue follow-up questions.
        if (normalizedQuestion.contains("overdue")
                || normalizedQuestion.contains("pending follow")
                || normalizedQuestion.contains("missed follow")
                || normalizedQuestion.contains("follow-ups due")) {

            return getOverdueReport();
        }

        // 3. Check for target progress questions.
        if (normalizedQuestion.contains("target")
                || normalizedQuestion.contains("achievement")
                || normalizedQuestion.contains("performance")
                || normalizedQuestion.contains("progress")) {

            return getTargetProgressReport();
        }

        // 4. Handle date-change requests safely.
        if (normalizedQuestion.contains("change date")
                || normalizedQuestion.contains("reschedule")
                || normalizedQuestion.contains("update follow-up")) {

            return "Follow-up date changes require an approval workflow. "
                    + "Please provide the opportunity ID and proposed date. "
                    + "No record has been changed.";
        }

        // 5. Help response.
        return getHelpMessage();
    }

    private String getOverdueReport() {

        LocalDate referenceDate = getReferenceDate();

        List<Opportunity> overdueOpportunities =
                salesTools.getOverdueOpportunities(referenceDate);

        List<Opportunity> allOpportunities =
                salesTools.getAllOpportunities();

        StringBuilder response = new StringBuilder();

        response.append("OVERDUE FOLLOW-UP REPORT\n");
        response.append("Reference date: ")
                .append(referenceDate)
                .append("\n");

        response.append("Total overdue opportunities: ")
                .append(overdueOpportunities.size())
                .append("\n\n");

        for (Opportunity opportunity : overdueOpportunities) {

            response.append("Record ID: ")
                    .append(opportunity.getRecordId())
                    .append("\n");

            response.append("Customer: ")
                    .append(opportunity.getCustomerName())
                    .append("\n");

            response.append("Owner: ")
                    .append(isBlank(opportunity.getOwnerName())
                            ? "Unassigned"
                            : opportunity.getOwnerName())
                    .append("\n");

            response.append("Stage: ")
                    .append(opportunity.getDealStage())
                    .append("\n");

            response.append("Deal value: ₹")
                    .append(opportunity.getDealValueInr())
                    .append("\n");

            response.append("Follow-up date: ")
                    .append(opportunity.getNextFollowUpDate())
                    .append("\n");

            response.append("-------------------------\n");
        }

        // Blank dates are unknown, not overdue.
        List<Opportunity> unknownFollowUps = allOpportunities.stream()
                .filter(this::isOpenOpportunity)
                .filter(opportunity ->
                        opportunity.getNextFollowUpDate() == null)
                .toList();

        response.append("\nFOLLOW-UP DATES NEEDING REVIEW\n");
        response.append("Unknown follow-up date records: ")
                .append(unknownFollowUps.size())
                .append("\n");

        for (Opportunity opportunity : unknownFollowUps) {
            response.append("- ")
                    .append(opportunity.getRecordId())
                    .append(" | ")
                    .append(opportunity.getCustomerName())
                    .append(" | Owner: ")
                    .append(isBlank(opportunity.getOwnerName())
                            ? "Unassigned"
                            : opportunity.getOwnerName())
                    .append("\n");
        }

        response.append("\nGuidance: ")
                .append(salesTools.getPlaybookSection("02"))
                .append("\n\nEvidence and trust: ")
                .append(salesTools.getPlaybookSection("08"));

        return response.toString();
    }

    private String getTargetProgressReport() {

        LocalDate referenceDate = getReferenceDate();
        YearMonth requestedMonth = YearMonth.from(referenceDate);

        List<Opportunity> opportunities =
                salesTools.getAllOpportunities();

        Map<String, BigDecimal> progress =
                salesTools.getOwnerTargetProgress(referenceDate);

        StringBuilder response = new StringBuilder();

        response.append("OWNER TARGET PROGRESS REPORT\n");
        response.append("Target month: ")
                .append(requestedMonth)
                .append("\n");

        response.append("Reference date: ")
                .append(referenceDate)
                .append("\n\n");

        for (Map.Entry<String, BigDecimal> entry : progress.entrySet()) {

            String ownerName = entry.getKey();
            BigDecimal percentage = entry.getValue();

            BigDecimal target = opportunities.stream()
                    .filter(opportunity ->
                            ownerName.equals(opportunity.getOwnerName()))
                    .filter(opportunity ->
                            requestedMonth.toString().equals(
                                    opportunity.getTargetMonth()))
                    .map(Opportunity::getMonthlyTargetInr)
                    .filter(value -> value != null
                            && value.compareTo(BigDecimal.ZERO) > 0)
                    .findFirst()
                    .orElse(BigDecimal.ZERO);

            List<Opportunity> wonRecords = opportunities.stream()
                    .filter(opportunity ->
                            ownerName.equals(opportunity.getOwnerName()))
                    .filter(opportunity ->
                            "Won".equalsIgnoreCase(
                                    opportunity.getDealStage()))
                    .filter(opportunity ->
                            opportunity.getLastInteractionDate() != null)
                    .filter(opportunity ->
                            YearMonth.from(
                                            opportunity.getLastInteractionDate())
                                    .equals(requestedMonth))
                    .filter(opportunity ->
                            !opportunity.getLastInteractionDate()
                                    .isAfter(referenceDate))
                    .toList();

            BigDecimal achieved = wonRecords.stream()
                    .map(Opportunity::getDealValueInr)
                    .filter(value -> value != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            response.append("Owner: ")
                    .append(ownerName)
                    .append("\n");

            response.append("Monthly target: ₹")
                    .append(target)
                    .append("\n");

            response.append("Achieved value: ₹")
                    .append(achieved)
                    .append("\n");

            response.append("Target progress: ")
                    .append(percentage)
                    .append("%\n");

            response.append("Won record evidence: ");

            if (wonRecords.isEmpty()) {
                response.append("No qualifying Won records.");
            } else {
                for (Opportunity won : wonRecords) {
                    response.append(won.getRecordId())
                            .append(" (₹")
                            .append(won.getDealValueInr())
                            .append("), ");
                }
            }

            response.append("\n-------------------------\n");
        }

        response.append("\nCalculation note: ")
                .append("Last interaction date is used as a proxy for "
                        + "the close date because actual close dates "
                        + "are not supplied in the dataset.");

        response.append("\n\nGuidance: ")
                .append(salesTools.getPlaybookSection("08"));

        return response.toString();
    }

    private String getOpportunityDetails(String recordId) {

        Opportunity opportunity =
                salesTools.getOpportunityById(recordId);

        if (opportunity == null) {
            return "No opportunity found with record ID: " + recordId;
        }

        StringBuilder response = new StringBuilder();

        response.append("OPPORTUNITY DETAILS\n\n");

        response.append("Record ID: ")
                .append(opportunity.getRecordId())
                .append("\n");

        response.append("Customer: ")
                .append(opportunity.getCustomerName())
                .append("\n");

        response.append("City: ")
                .append(opportunity.getCity())
                .append("\n");

        response.append("Owner: ")
                .append(isBlank(opportunity.getOwnerName())
                        ? "Unassigned"
                        : opportunity.getOwnerName())
                .append("\n");

        response.append("Team: ")
                .append(opportunity.getTeam())
                .append("\n");

        response.append("Deal stage: ")
                .append(opportunity.getDealStage())
                .append("\n");

        response.append("Deal value: ₹")
                .append(opportunity.getDealValueInr())
                .append("\n");

        response.append("Next follow-up: ")
                .append(opportunity.getNextFollowUpDate())
                .append("\n");

        response.append("Notes: ")
                .append(opportunity.getNotes())
                .append("\n");

        response.append("\nImportant: The deal stage in the CSV is "
                + "the authoritative status. Notes are supporting "
                + "source data and may contain conflicting information.");

        response.append("\n\nPlaybook guidance:\n")
                .append(salesTools.getPlaybookSection("04"))
                .append("\n")
                .append(salesTools.getPlaybookSection("05"))
                .append("\n")
                .append(salesTools.getPlaybookSection("08"));

        return response.toString();
    }

    private boolean isOpenOpportunity(Opportunity opportunity) {

        String stage = opportunity.getDealStage();

        return stage != null
                && !stage.equalsIgnoreCase("Won")
                && !stage.equalsIgnoreCase("Lost");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String getHelpMessage() {

        return """
                SALES OPERATIONS DEMO AGENT

                You can ask questions such as:

                1. Show me overdue opportunities.
                2. What is the target progress for each owner?
                3. Give me details about D-1011.
                4. Change the follow-up date for an opportunity.

                This demo uses local CSV data and the sales playbook.
                No live AI model or external API is being called.
                """;
    }
}
