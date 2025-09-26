package com.bank.online_web_bank.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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


    public boolean isError() {
        return Boolean.FALSE.equals(this.success);
    }
}