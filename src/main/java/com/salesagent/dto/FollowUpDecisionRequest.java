package com.salesagent.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FollowUpDecisionRequest {

    @NotNull(message = "Approval decision is required")
    private Boolean approved;
}
