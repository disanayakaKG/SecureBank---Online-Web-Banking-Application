package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.CreateLoanProductRequest;
import com.bank.online_web_bank.dto.request.UpdateLoanProductRequest;
import com.bank.online_web_bank.dto.response.LoanProductResponse;
import com.bank.online_web_bank.entity.LoanProduct;

/**
 * LoanProductMapper - Simple and comprehensive mapper for LoanProduct entity
 * University Level Implementation for Sri Lankan banking system
 */
public class LoanProductMapper {
    
    // LoanProduct entity → LoanProductResponse
    public static LoanProductResponse toResponse(LoanProduct loanProduct) {
        if (loanProduct == null) {
            return null;
        }
        
        return LoanProductResponse.builder()
                .productId(loanProduct.getProductId())
                .productCode(loanProduct.getProductCode())
                .productName(loanProduct.getProductName())
                .loanType(loanProduct.getLoanType())
                .currentInterestRate(loanProduct.getCurrentInterestRate())
                .minInterestRate(loanProduct.getMinInterestRate())
                .maxInterestRate(loanProduct.getMaxInterestRate())
                .minAmount(loanProduct.getMinAmount())
                .maxAmount(loanProduct.getMaxAmount())
                .minTenureMonths(loanProduct.getMinTenureMonths())
                .maxTenureMonths(loanProduct.getMaxTenureMonths())
                .processingFee(loanProduct.getProcessingFee())
                .isActive(loanProduct.getIsActive())
                .description(loanProduct.getDescription())
                .createdAt(loanProduct.getCreatedAt())
                .updatedAt(loanProduct.getUpdatedAt())
                .availableForOnlineApplication(loanProduct.getIsActive())
                .build();
    }
    
    // CreateLoanProductRequest → LoanProduct entity
    public static LoanProduct toEntity(CreateLoanProductRequest request) {
        if (request == null) {
            return null;
        }
        
        return LoanProduct.builder()
                .productCode(request.getProductCode().toUpperCase())
                .productName(request.getProductName())
                .loanType(request.getLoanType())
                .currentInterestRate(request.getInterestRate())
                .minInterestRate(request.getMinInterestRate())
                .maxInterestRate(request.getMaxInterestRate())
                .minAmount(request.getMinAmount())
                .maxAmount(request.getMaxAmount())
                .minTenureMonths(request.getMinTenureMonths())
                .maxTenureMonths(request.getMaxTenureMonths())
                .processingFee(request.getProcessingFee())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .description(request.getDescription())
                .build();
    }
    
    // UpdateLoanProductRequest → LoanProduct entity (partial update)
    public static void updateEntity(LoanProduct existingProduct, UpdateLoanProductRequest request) {
        if (existingProduct == null || request == null) {
            return;
        }
        
        // Update product information
        if (request.getProductName() != null) {
            existingProduct.setProductName(request.getProductName());
        }
        
        // Update interest rates
        if (request.getInterestRate() != null) {
            existingProduct.setCurrentInterestRate(request.getInterestRate());
        }
        
        if (request.getMinInterestRate() != null) {
            existingProduct.setMinInterestRate(request.getMinInterestRate());
        }
        
        if (request.getMaxInterestRate() != null) {
            existingProduct.setMaxInterestRate(request.getMaxInterestRate());
        }
        
        // Update amount limits
        if (request.getMinAmount() != null) {
            existingProduct.setMinAmount(request.getMinAmount());
        }
        
        if (request.getMaxAmount() != null) {
            existingProduct.setMaxAmount(request.getMaxAmount());
        }
        
        // Update tenure limits
        if (request.getMinTenureMonths() != null) {
            existingProduct.setMinTenureMonths(request.getMinTenureMonths());
        }
        
        if (request.getMaxTenureMonths() != null) {
            existingProduct.setMaxTenureMonths(request.getMaxTenureMonths());
        }
        
        // Update fees
        if (request.getProcessingFee() != null) {
            existingProduct.setProcessingFee(request.getProcessingFee());
        }
        
        // Update status
        if (request.getIsActive() != null) {
            existingProduct.setIsActive(request.getIsActive());
        }
        
        // Update description
        if (request.getDescription() != null) {
            existingProduct.setDescription(request.getDescription());
        }
    }
    
    // Helper method for validation
    public static boolean isValidCreateRequest(CreateLoanProductRequest request) {
        if (request == null) {
            return false;
        }
        
        // Basic validation
        if (request.getProductCode() == null || request.getProductCode().trim().isEmpty()) {
            return false;
        }
        
        if (request.getProductName() == null || request.getProductName().trim().isEmpty()) {
            return false;
        }
        
        if (request.getLoanType() == null) {
            return false;
        }
        
        // Financial validation
        if (request.getInterestRate() == null || request.getInterestRate().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (request.getMinAmount() == null || request.getMaxAmount() == null) {
            return false;
        }
        
        if (request.getMinAmount().compareTo(request.getMaxAmount()) > 0) {
            return false;
        }
        
        if (request.getMinTenureMonths() == null || request.getMaxTenureMonths() == null) {
            return false;
        }
        
        if (request.getMinTenureMonths() > request.getMaxTenureMonths()) {
            return false;
        }
        
        return true;
    }
    
    // Helper method for update validation
    public static boolean isValidUpdateRequest(UpdateLoanProductRequest request) {
        if (request == null) {
            return false;
        }
        
        // At least one field should be updated
        return request.hasAnyUpdate();
    }
    
    // Helper method to check interest rate bounds
    public static boolean isValidInterestRateRange(java.math.BigDecimal min, java.math.BigDecimal current, java.math.BigDecimal max) {
        if (min == null || current == null || max == null) {
            return current != null && current.compareTo(java.math.BigDecimal.ZERO) > 0;
        }
        
        return min.compareTo(current) <= 0 && current.compareTo(max) <= 0;
    }
    
    // Helper method to generate product code
    public static String generateProductCode(String loanTypePrefix, Long sequence) {
        if (loanTypePrefix == null || sequence == null) {
            return "LP" + System.currentTimeMillis();
        }
        
        return loanTypePrefix.toUpperCase() + String.format("%03d", sequence);
    }
    
    // Helper method for product comparison
    public static boolean isMoreCompetitive(LoanProduct product1, LoanProduct product2) {
        if (product1 == null || product2 == null) {
            return false;
        }
        
        // Compare based on interest rate and processing fee
        int rateComparison = product1.getCurrentInterestRate().compareTo(product2.getCurrentInterestRate());
        if (rateComparison != 0) {
            return rateComparison < 0; // Lower rate is better
        }
        
        // If rates are equal, compare processing fees
        return product1.getProcessingFee().compareTo(product2.getProcessingFee()) <= 0;
    }
    
    // Summary response for listing views
    public static LoanProductResponse toSummaryResponse(LoanProduct loanProduct) {
        if (loanProduct == null) {
            return null;
        }
        
        return LoanProductResponse.builder()
                .productId(loanProduct.getProductId())
                .productCode(loanProduct.getProductCode())
                .productName(loanProduct.getProductName())
                .loanType(loanProduct.getLoanType())
                .currentInterestRate(loanProduct.getCurrentInterestRate())
                .minAmount(loanProduct.getMinAmount())
                .maxAmount(loanProduct.getMaxAmount())
                .minTenureMonths(loanProduct.getMinTenureMonths())
                .maxTenureMonths(loanProduct.getMaxTenureMonths())
                .processingFee(loanProduct.getProcessingFee())
                .isActive(loanProduct.getIsActive())
                .availableForOnlineApplication(loanProduct.getIsActive())
                .build();
    }
    
    // Helper method to check if product matches loan type requirements
    public static boolean matchesLoanTypeRequirements(LoanProduct product, CreateLoanProductRequest request) {
        if (product == null || request == null || request.getLoanType() == null) {
            return false;
        }
        
        // Check if the configured limits align with loan type standards
        return product.getMinAmount().compareTo(request.getLoanType().getMinimumAmount()) >= 0 &&
               product.getMaxTenureMonths() <= request.getLoanType().getMaxTenureMonths();
    }
    
    // Helper method for bulk operations
    public static java.util.List<LoanProductResponse> toResponseList(java.util.List<LoanProduct> products) {
        if (products == null) {
            return null;
        }
        
        return products.stream()
                .map(LoanProductMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }
    
    // Helper method for active products only
    public static java.util.List<LoanProductResponse> toActiveProductsResponse(java.util.List<LoanProduct> products) {
        if (products == null) {
            return null;
        }
        
        return products.stream()
                .filter(product -> Boolean.TRUE.equals(product.getIsActive()))
                .map(LoanProductMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }
}
