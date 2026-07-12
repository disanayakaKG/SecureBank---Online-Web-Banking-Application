package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequestResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userFullName;
    private String accountType;
    private BigDecimal initialDeposit;
    private String status;
    private String adminComments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
