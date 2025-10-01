package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.CreateLoanProductRequest;
import com.bank.online_web_bank.dto.request.UpdateLoanProductRequest;
import com.bank.online_web_bank.dto.response.LoanProductResponse;
import com.bank.online_web_bank.entity.LoanProduct;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.LoanType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface LoanProductService {
    
    // ========== LOAN PRODUCT CREATION & MANAGEMENT ==========

    LoanProductResponse createLoanProduct(CreateLoanProductRequest request, User createdBy);

    LoanProductResponse updateLoanProduct(Long productId, UpdateLoanProductRequest request, User updatedBy);

    LoanProductResponse activateLoanProduct(Long productId, User activatedBy);

    LoanProductResponse deactivateLoanProduct(Long productId, String reason, User deactivatedBy);
    
    void deleteLoanProduct(Long productId, User deletedBy);

    String generateProductCode(LoanType loanType);
    
    // ========== LOAN PRODUCT RETRIEVAL ==========
    
    LoanProductResponse getLoanProductById(Long productId);

    LoanProduct getLoanProductEntityById(Long productId);

    LoanProductResponse getLoanProductByCode(String productCode);

    List<LoanProductResponse> getAllLoanProducts();

    Page<LoanProductResponse> getAllLoanProducts(Pageable pageable);

    List<LoanProductResponse> getActiveLoanProducts();

    List<LoanProductResponse> getLoanProductsByType(LoanType loanType);

    List<LoanProductResponse> getActiveLoanProductsByType(LoanType loanType);
    
    // ========== INTEREST RATE MANAGEMENT ==========

    LoanProductResponse updateInterestRate(Long productId, BigDecimal newRate, User updatedBy);

    List<LoanProductResponse> updateInterestRatesForType(LoanType loanType, BigDecimal newRate, User updatedBy);

    List<LoanProductResponse> getProductsByInterestRateRange(BigDecimal minRate, BigDecimal maxRate);

    List<LoanProductResponse> getProductsByTypeOrderByRate(LoanType loanType);
    
    // ========== PRODUCT ELIGIBILITY & FILTERING ==========

    List<LoanProductResponse> getEligibleProductsForAmount(BigDecimal amount);

    List<LoanProductResponse> getEligibleProductsForTenure(int tenureMonths);

    List<LoanProductResponse> getEligibleProducts(BigDecimal amount, int tenureMonths);

    List<LoanProductResponse> getEligibleProductsForCustomer(Long customerId, BigDecimal requestedAmount, 
                                                           int tenureMonths, BigDecimal monthlyIncome);

    boolean isCustomerEligibleForProduct(Long customerId, Long productId, BigDecimal requestedAmount);
    
    // ========== PRODUCT COMPARISON & ANALYSIS ==========

    List<LoanProductResponse> compareProductsByType(LoanType loanType);
    
    List<LoanProductResponse> getBestProductsByRate(LoanType loanType, int limit);

    List<LoanProductResponse> getProductRecommendations(Long customerId, LoanType loanType, 
                                                      BigDecimal requestedAmount);

    BigDecimal calculateEMIForProduct(Long productId, BigDecimal amount, int tenureMonths);
    
    BigDecimal calculateTotalCostForProduct(Long productId, BigDecimal amount, int tenureMonths);
    
    // ========== PRODUCT VALIDATION ==========

    boolean validateLoanProduct(CreateLoanProductRequest request);
    
    boolean validateLoanProductUpdate(Long productId, UpdateLoanProductRequest request);
    
    boolean isProductCodeUnique(String productCode);
    
    boolean validateInterestRateRanges(BigDecimal minRate, BigDecimal maxRate, BigDecimal currentRate);

    boolean validateAmountRanges(BigDecimal minAmount, BigDecimal maxAmount);

    boolean validateTenureRanges(int minTenure, int maxTenure);
    
    // ========== PRODUCT REPORTING & ANALYTICS ==========

    Map<String, Object> getProductUsageStatistics(Long productId);

    Map<String, Object> getProductPerformanceReport(LoanType loanType);

    Map<String, Object> getLoanPortfolioByProducts();

    Map<String, Object> getActiveProductsSummary();

    List<LoanProductResponse> getMostPopularProducts(int limit);
    
    // ========== PRODUCT CONFIGURATION ==========

    LoanProductResponse updateProcessingFee(Long productId, BigDecimal newFee, User updatedBy);

    LoanProductResponse updateAmountLimits(Long productId, BigDecimal minAmount, BigDecimal maxAmount, User updatedBy);

    LoanProductResponse updateTenureLimits(Long productId, int minTenure, int maxTenure, User updatedBy);

    List<LoanProductResponse> bulkUpdateProducts(List<Long> productIds, UpdateLoanProductRequest request, User updatedBy);
    
    // ========== PRODUCT LIFECYCLE MANAGEMENT ==========

    LoanProductResponse archiveProduct(Long productId, String reason, User archivedBy);

    LoanProductResponse cloneProduct(Long productId, CreateLoanProductRequest modifications, User createdBy);

    LoanProductResponse importProductFromTemplate(String templateName, CreateLoanProductRequest customizations, User createdBy);
    
    // ========== SYSTEM INTEGRATION ==========

    void updateRatesFromSystemConfig();
    
    void synchronizeWithMarketRates();

    List<LoanProductResponse> getProductsRequiringRateUpdates();
    
    // ========== SEARCH & FILTERING ==========

    List<LoanProductResponse> searchProducts(String searchTerm);

    List<LoanProductResponse> filterProducts(LoanType loanType, BigDecimal minRate, BigDecimal maxRate, 
                                           Boolean isActive, BigDecimal minAmount, BigDecimal maxAmount);
    
    List<LoanProductResponse> getFeaturedProducts();

    List<LoanProductResponse> getOnlineApplicationProducts();
    
    // ========== PERMISSION & ACCESS CONTROL ==========

    boolean canCreateLoanProduct(User user);

    boolean canModifyLoanProduct(Long productId, User user);
 
    boolean canManageProductStatus(User user);

    boolean canUpdateInterestRates(User user);
}