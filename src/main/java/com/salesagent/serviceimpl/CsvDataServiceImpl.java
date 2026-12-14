package com.salesagent.serviceimpl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import com.salesagent.entity.Opportunity;
import com.salesagent.service.CsvDataService;

import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvDataServiceImpl implements CsvDataService {

    @Override
    public List<Opportunity> loadOpportunities() {

        List<Opportunity> opportunities = new ArrayList<>();

        InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream("sales_records.csv");

        if (inputStream == null) {
            throw new IllegalStateException(
                    "sales_records.csv not found in resources"
            );
        }

        try (
                Reader reader = new InputStreamReader(
                        inputStream, StandardCharsets.UTF_8
                );

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .get()
                        .parse(reader)
        ) {

            for (CSVRecord row : parser) {

                Opportunity opportunity = new Opportunity();

                opportunity.setRecordId(row.get("record_id"));
                opportunity.setCustomerId(row.get("customer_id"));
                opportunity.setCustomerName(row.get("customer_name"));
                opportunity.setCity(row.get("city"));

                opportunity.setOwnerId(row.get("owner_id"));
                opportunity.setOwnerName(row.get("owner_name"));
                opportunity.setTeam(row.get("team"));

                opportunity.setDealStage(row.get("deal_stage"));

                opportunity.setDealValueInr(
                        toBigDecimal(row.get("deal_value_inr"))
                );

                opportunity.setCreatedDate(
                        toLocalDate(row.get("created_date"))
                );

                opportunity.setLastInteractionDate(
                        toLocalDate(row.get("last_interaction_date"))
                );

                opportunity.setNextFollowUpDate(
                        toLocalDate(row.get("next_follow_up_date"))
                );

                opportunity.setMonthlyTargetInr(
                        toBigDecimal(row.get("monthly_target_inr"))
                );

                opportunity.setTargetMonth(row.get("target_month"));
                opportunity.setNotes(row.get("notes"));

                opportunities.add(opportunity);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error while reading sales CSV", e
            );
        }

        return opportunities;
    }

    private BigDecimal toBigDecimal(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return new BigDecimal(value.trim());
    }

    private LocalDate toLocalDate(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return LocalDate.parse(value.trim());
    }
}
