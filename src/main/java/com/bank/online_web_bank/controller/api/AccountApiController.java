package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AccountApiController {
    
    @Autowired
    private AccountService accountService;
    
    /**
     * Get Account by Account Number
     * GET /api/account/account-number/{accountNumber}
     * Used by cashier deposit/withdraw pages
     */
    @GetMapping("/account-number/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountByNumber(
            @PathVariable String accountNumber,
            HttpServletRequest httpRequest) {
        try {
            log.info("Getting account by number: {}", accountNumber);
            
            AccountResponse account = accountService.getAccountByNumber(accountNumber);
            
            return ResponseEntity.ok(
                ApiResponse.<AccountResponse>builder()
                    .success(true)
                    .message("Account retrieved successfully")
                    .data(account)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get account by number failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<AccountResponse>builder()
                    .success(false)
                    .message("Account not found")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
}
