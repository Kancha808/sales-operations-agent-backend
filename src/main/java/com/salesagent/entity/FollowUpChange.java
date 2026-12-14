package com.salesagent.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FollowUpChange {
    private String changeId;
    private String recordId;
    private String customerName;
    private LocalDate oldDate;
    private LocalDate proposedDate;
    private String status;
    private String message;

}
