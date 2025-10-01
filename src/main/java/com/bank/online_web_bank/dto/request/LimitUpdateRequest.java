package com.bank.online_web_bank.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LimitUpdateRequest {
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Daily limit must be positive")
    private BigDecimal requestedDailyLimit;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Per transaction limit must be positive")
    private BigDecimal requestedPerTransactionLimit;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Monthly limit must be positive")
    private BigDecimal requestedMonthlyLimit;
    
    @NotNull(message = "Reason is required")
    @Size(min = 10, max = 500, message = "Reason must be between 10 and 500 characters")
    private String requestReason;
}