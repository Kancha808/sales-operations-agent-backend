package com.salesagent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FollowUpChangeRequest {

    @NotBlank(message = "Record ID is required")
    private String recordId;

    @NotNull(message = "Proposed date is required")
    private LocalDate proposedDate;
}
