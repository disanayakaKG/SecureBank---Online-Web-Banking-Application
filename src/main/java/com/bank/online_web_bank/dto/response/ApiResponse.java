package com.bank.online_web_bank.dto.response;

import com.bank.online_web_bank.entity.KYCDocument;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * ApiResponse - Standardized API response wrapper for banking system
 * University Level Implementation with comprehensive error handling
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    // Core response fields
    private Boolean success;
    private String message;
    private T data;
    
    // Error handling
    private String errorCode;
    private String errorDetails;
    private List<String> errors; // For multiple validation errors
    private Map<String, String> fieldErrors; // For field-specific validation errors
    
    // Metadata
    private Integer statusCode;
    private String requestId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    
    private String version;
    private String path;
    
    // Pagination support for list responses
    private PaginationMetadata pagination;
    
    // Banking-specific metadata
    private String transactionReference;
    private String sessionId;
    private Boolean requiresAdditionalVerification;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationMetadata {
        private Integer page;
        private Integer size;
        private Long totalElements;
        private Integer totalPages;
        private Boolean hasNext;
        private Boolean hasPrevious;
    }
    
    // Success response builders
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .message("Operation completed successfully")
            .data(data)
            .statusCode(200)
            .build();
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .statusCode(200)
            .build();
    }
    
    public static <T> ApiResponse<T> success(String message, T data, Integer statusCode) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .statusCode(statusCode)
            .build();
    }
    
    // Success with pagination
    public static <T> ApiResponse<T> successWithPagination(String message, T data, PaginationMetadata pagination) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .pagination(pagination)
            .statusCode(200)
            .build();
    }
    
    // Banking-specific success responses
    public static <T> ApiResponse<T> successWithTransaction(String message, T data, String transactionRef) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .transactionReference(transactionRef)
            .statusCode(200)
            .build();
    }
    
    public static <T> ApiResponse<T> successWithVerification(String message, T data, Boolean requiresVerification) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .requiresAdditionalVerification(requiresVerification)
            .statusCode(200)
            .build();
    }
    
    // Error response builders
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .statusCode(400)
            .build();
    }
    
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode(errorCode)
            .statusCode(400)
            .build();
    }
    
    public static <T> ApiResponse<T> error(String message, String errorCode, Integer statusCode) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode(errorCode)
            .statusCode(statusCode)
            .build();
    }
    
    public static <T> ApiResponse<T> error(String message, String errorCode, String errorDetails) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode(errorCode)
            .errorDetails(errorDetails)
            .statusCode(400)
            .build();
    }
    
    // Validation error responses
    public static <T> ApiResponse<T> validationError(String message, List<String> errors) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("VALIDATION_ERROR")
            .errors(errors)
            .statusCode(400)
            .build();
    }
    
    public static <T> ApiResponse<T> validationError(String message, Map<String, String> fieldErrors) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("VALIDATION_ERROR")
            .fieldErrors(fieldErrors)
            .statusCode(400)
            .build();
    }
    
    // Banking-specific error responses
    public static <T> ApiResponse<T> unauthorizedError(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("UNAUTHORIZED")
            .statusCode(401)
            .build();
    }
    
    public static <T> ApiResponse<T> forbiddenError(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("FORBIDDEN")
            .statusCode(403)
            .build();
    }
    
    public static <T> ApiResponse<T> notFoundError(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("NOT_FOUND")
            .statusCode(404)
            .build();
    }
    
    public static <T> ApiResponse<T> insufficientBalanceError(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("INSUFFICIENT_BALANCE")
            .statusCode(400)
            .build();
    }
    
    public static <T> ApiResponse<T> accountNotFoundError(String accountNumber) {
        return ApiResponse.<T>builder()
            .success(false)
            .message("Account not found: " + accountNumber)
            .errorCode("ACCOUNT_NOT_FOUND")
            .statusCode(404)
            .build();
    }
    
    public static <T> ApiResponse<T> transactionError(String message, String transactionRef) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("TRANSACTION_ERROR")
            .transactionReference(transactionRef)
            .statusCode(400)
            .build();
    }
    
    public static <T> ApiResponse<T> systemError(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .errorCode("SYSTEM_ERROR")
            .statusCode(500)
            .build();
    }
    
    // Builder pattern helpers
    public ApiResponse<T> withRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }
    
    public ApiResponse<T> withPath(String path) {
        this.path = path;
        return this;
    }
    
    public ApiResponse<T> withVersion(String version) {
        this.version = version;
        return this;
    }
    
    public ApiResponse<T> withSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }
    
    // Utility methods
    public boolean isSuccess() {
        return Boolean.TRUE.equals(this.success);
    }
    
    public boolean isError() {
        return Boolean.FALSE.equals(this.success);
    }
    
    public boolean hasData() {
        return this.data != null;
    }
    
    public boolean hasErrors() {
        return (this.errors != null && !this.errors.isEmpty()) || 
               (this.fieldErrors != null && !this.fieldErrors.isEmpty());
    }
    
    public boolean hasPagination() {
        return this.pagination != null;
    }
    
    public boolean requiresVerification() {
        return Boolean.TRUE.equals(this.requiresAdditionalVerification);
    }
    
    // Static factory methods for common banking responses
    public static <T> ApiResponse<T> loginSuccess(T userData, String sessionId) {
        return ApiResponse.<T>builder()
            .success(true)
            .message("Login successful")
            .data(userData)
            .sessionId(sessionId)
            .statusCode(200)
            .build();
    }
    
    public static <T> ApiResponse<T> transferSuccess(T transferData, String transactionRef) {
        return ApiResponse.<T>builder()
            .success(true)
            .message("Transfer completed successfully")
            .data(transferData)
            .transactionReference(transactionRef)
            .statusCode(200)
            .build();
    }
    
    public static <T> ApiResponse<T> loanApplicationSubmitted(T loanData) {
        return ApiResponse.<T>builder()
            .success(true)
            .message("Loan application submitted successfully and is under review")
            .data(loanData)
            .requiresAdditionalVerification(true)
            .statusCode(201)
            .build();
    }
}