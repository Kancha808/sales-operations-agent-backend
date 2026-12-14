package com.salesagent.entity;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class Opportunity {

    private String recordId;
    private String customerId;
    private String customerName;
    private String city;

    private String ownerId;
    private String ownerName;
    private String team;

    private String dealStage;
    private BigDecimal dealValueInr;

    private LocalDate createdDate;
    private LocalDate lastInteractionDate;
    private LocalDate nextFollowUpDate;

    private BigDecimal monthlyTargetInr;
    private String targetMonth;

    private String notes;
}
