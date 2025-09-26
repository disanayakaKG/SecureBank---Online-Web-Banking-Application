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

/**
 * LoanProductService - University Level Interface
 * Comprehensive loan product management service for banking operations
 * Handles loan product configuration, management, and business logic
 */
public interface LoanProductService {
    
    // ========== LOAN PRODUCT CREATION & MANAGEMENT ==========
    
    /**
     * Create a new loan product
     */
    LoanProductResponse createLoanProduct(CreateLoanProductRequest request, User createdBy);
    
    /**
     * Update existing loan product
     */
    LoanProductResponse updateLoanProduct(Long productId, UpdateLoanProductRequest request, User updatedBy);
    
    /**
     * Activate loan product
     */
    LoanProductResponse activateLoanProduct(Long productId, User activatedBy);
    
    /**
     * Deactivate loan product
     */
    LoanProductResponse deactivateLoanProduct(Long productId, String reason, User deactivatedBy);
    
    /**
     * Delete loan product (soft delete)
     */
    void deleteLoanProduct(Long productId, User deletedBy);
    
    /**
     * Generate unique product code
     */
    String generateProductCode(LoanType loanType);
    
    // ========== LOAN PRODUCT RETRIEVAL ==========
    
    /**
     * Get loan product by ID
     */
    LoanProductResponse getLoanProductById(Long productId);
    
    /**
     * Get loan product entity by ID (for internal use)
     */
    LoanProduct getLoanProductEntityById(Long productId);
    
    /**
     * Get loan product by product code
     */
    LoanProductResponse getLoanProductByCode(String productCode);
    
    /**
     * Get all loan products
     */
    List<LoanProductResponse> getAllLoanProducts();
    
    /**
     * Get all loan products with pagination
     */
    Page<LoanProductResponse> getAllLoanProducts(Pageable pageable);
    
    /**
     * Get active loan products only
     */
    List<LoanProductResponse> getActiveLoanProducts();
    
    /**
     * Get loan products by type
     */
    List<LoanProductResponse> getLoanProductsByType(LoanType loanType);
    
    /**
     * Get active loan products by type
     */
    List<LoanProductResponse> getActiveLoanProductsByType(LoanType loanType);
    
    // ========== INTEREST RATE MANAGEMENT ==========
    
    /**
     * Update interest rate for a specific product
     */
    LoanProductResponse updateInterestRate(Long productId, BigDecimal newRate, User updatedBy);
    
    /**
     * Update interest rates for all products of a type
     */
    List<LoanProductResponse> updateInterestRatesForType(LoanType loanType, BigDecimal newRate, User updatedBy);
    
    /**
     * Get products by interest rate range
     */
    List<LoanProductResponse> getProductsByInterestRateRange(BigDecimal minRate, BigDecimal maxRate);
    
    /**
     * Get products by type ordered by interest rate
     */
    List<LoanProductResponse> getProductsByTypeOrderByRate(LoanType loanType);
    
    // ========== PRODUCT ELIGIBILITY & FILTERING ==========
    
    /**
     * Get eligible products for loan amount
     */
    List<LoanProductResponse> getEligibleProductsForAmount(BigDecimal amount);
    
    /**
     * Get eligible products for tenure
     */
    List<LoanProductResponse> getEligibleProductsForTenure(int tenureMonths);
    
    /**
     * Get eligible products for amount and tenure
     */
    List<LoanProductResponse> getEligibleProducts(BigDecimal amount, int tenureMonths);
    
    /**
     * Get eligible products for customer (comprehensive check)
     */
    List<LoanProductResponse> getEligibleProductsForCustomer(Long customerId, BigDecimal requestedAmount, 
                                                           int tenureMonths, BigDecimal monthlyIncome);
    
    /**
     * Check if customer is eligible for specific product
     */
    boolean isCustomerEligibleForProduct(Long customerId, Long productId, BigDecimal requestedAmount);
    
    // ========== PRODUCT COMPARISON & ANALYSIS ==========
    
    /**
     * Compare loan products by type
     */
    List<LoanProductResponse> compareProductsByType(LoanType loanType);
    
    /**
     * Get best products by lowest interest rate
     */
    List<LoanProductResponse> getBestProductsByRate(LoanType loanType, int limit);
    
    /**
     * Get product recommendations for customer
     */
    List<LoanProductResponse> getProductRecommendations(Long customerId, LoanType loanType, 
                                                      BigDecimal requestedAmount);
    
    /**
     * Calculate EMI for product and amount
     */
    BigDecimal calculateEMIForProduct(Long productId, BigDecimal amount, int tenureMonths);
    
    /**
     * Calculate total cost for product
     */
    BigDecimal calculateTotalCostForProduct(Long productId, BigDecimal amount, int tenureMonths);
    
    // ========== PRODUCT VALIDATION ==========
    
    /**
     * Validate loan product configuration
     */
    boolean validateLoanProduct(CreateLoanProductRequest request);
    
    /**
     * Validate product update
     */
    boolean validateLoanProductUpdate(Long productId, UpdateLoanProductRequest request);
    
    /**
     * Check if product code is unique
     */
    boolean isProductCodeUnique(String productCode);
    
    /**
     * Validate interest rate ranges
     */
    boolean validateInterestRateRanges(BigDecimal minRate, BigDecimal maxRate, BigDecimal currentRate);
    
    /**
     * Validate amount ranges
     */
    boolean validateAmountRanges(BigDecimal minAmount, BigDecimal maxAmount);
    
    /**
     * Validate tenure ranges
     */
    boolean validateTenureRanges(int minTenure, int maxTenure);
    
    // ========== PRODUCT REPORTING & ANALYTICS ==========
    
    /**
     * Get product usage statistics
     */
    Map<String, Object> getProductUsageStatistics(Long productId);
    
    /**
     * Get product performance report
     */
    Map<String, Object> getProductPerformanceReport(LoanType loanType);
    
    /**
     * Get loan portfolio by products
     */
    Map<String, Object> getLoanPortfolioByProducts();
    
    /**
     * Get active products summary
     */
    Map<String, Object> getActiveProductsSummary();
    
    /**
     * Get most popular products
     */
    List<LoanProductResponse> getMostPopularProducts(int limit);
    
    // ========== PRODUCT CONFIGURATION ==========
    
    /**
     * Update processing fee for product
     */
    LoanProductResponse updateProcessingFee(Long productId, BigDecimal newFee, User updatedBy);
    
    /**
     * Update amount limits for product
     */
    LoanProductResponse updateAmountLimits(Long productId, BigDecimal minAmount, BigDecimal maxAmount, User updatedBy);
    
    /**
     * Update tenure limits for product
     */
    LoanProductResponse updateTenureLimits(Long productId, int minTenure, int maxTenure, User updatedBy);
    
    /**
     * Bulk update products configuration
     */
    List<LoanProductResponse> bulkUpdateProducts(List<Long> productIds, UpdateLoanProductRequest request, User updatedBy);
    
    // ========== PRODUCT LIFECYCLE MANAGEMENT ==========
    
    /**
     * Archive old loan product
     */
    LoanProductResponse archiveProduct(Long productId, String reason, User archivedBy);
    
    /**
     * Clone existing product with modifications
     */
    LoanProductResponse cloneProduct(Long productId, CreateLoanProductRequest modifications, User createdBy);
    
    /**
     * Import product from template
     */
    LoanProductResponse importProductFromTemplate(String templateName, CreateLoanProductRequest customizations, User createdBy);
    
    // ========== SYSTEM INTEGRATION ==========
    
    /**
     * Update all product rates from system config
     */
    void updateRatesFromSystemConfig();
    
    /**
     * Synchronize product rates with market rates
     */
    void synchronizeWithMarketRates();
    
    /**
     * Get products requiring rate updates
     */
    List<LoanProductResponse> getProductsRequiringRateUpdates();
    
    // ========== SEARCH & FILTERING ==========
    
    /**
     * Search products by name or code
     */
    List<LoanProductResponse> searchProducts(String searchTerm);
    
    /**
     * Filter products by criteria
     */
    List<LoanProductResponse> filterProducts(LoanType loanType, BigDecimal minRate, BigDecimal maxRate, 
                                           Boolean isActive, BigDecimal minAmount, BigDecimal maxAmount);
    
    /**
     * Get featured products for display
     */
    List<LoanProductResponse> getFeaturedProducts();
    
    /**
     * Get products for online application
     */
    List<LoanProductResponse> getOnlineApplicationProducts();
    
    // ========== PERMISSION & ACCESS CONTROL ==========
    
    /**
     * Check if user can create loan products
     */
    boolean canCreateLoanProduct(User user);
    
    /**
     * Check if user can modify loan product
     */
    boolean canModifyLoanProduct(Long productId, User user);
    
    /**
     * Check if user can activate/deactivate products
     */
    boolean canManageProductStatus(User user);
    
    /**
     * Check if user can update interest rates
     */
    boolean canUpdateInterestRates(User user);
}