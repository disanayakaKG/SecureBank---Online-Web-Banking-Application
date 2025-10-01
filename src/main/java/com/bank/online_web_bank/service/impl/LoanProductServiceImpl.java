package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.CreateLoanProductRequest;
import com.bank.online_web_bank.dto.request.UpdateLoanProductRequest;
import com.bank.online_web_bank.dto.response.LoanProductResponse;
import com.bank.online_web_bank.entity.LoanProduct;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.LoanType;

import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.mapper.LoanProductMapper;
import com.bank.online_web_bank.repository.LoanProductRepository;

import com.bank.online_web_bank.service.LoanProductService;
import com.bank.online_web_bank.service.AuditLogService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class LoanProductServiceImpl implements LoanProductService {
    
    @Autowired
    private LoanProductRepository loanProductRepository;
    
    
    @Autowired
    private AuditLogService auditLogService;
    
    // Product configuration constants
    private static final BigDecimal MIN_INTEREST_RATE = new BigDecimal("5.0");
    private static final BigDecimal MAX_INTEREST_RATE = new BigDecimal("30.0");
    private static final BigDecimal MIN_PRODUCT_AMOUNT = new BigDecimal("10000.00");
    private static final BigDecimal MAX_PROCESSING_FEE = new BigDecimal("10000.00");
    private static final int MIN_TENURE_MONTHS = 6;
    private static final int MAX_TENURE_MONTHS = 360;
    
    // ========== LOAN PRODUCT CREATION & MANAGEMENT ==========
    
    @Override
    public LoanProductResponse createLoanProduct(CreateLoanProductRequest request, User createdBy) {
        try {
            // Validate permissions
            if (!canCreateLoanProduct(createdBy)) {
                throw new ValidationException("Insufficient permissions to create loan product");
            }
            
            // Validate request
            if (!validateLoanProduct(request)) {
                throw new ValidationException("Invalid loan product configuration");
            }
            
            // Check product code uniqueness
            if (!isProductCodeUnique(request.getProductCode())) {
                throw new ValidationException("Product code already exists: " + request.getProductCode());
            }
            
            // Create product entity
            LoanProduct product = LoanProductMapper.toEntity(request);
            if (product.getProductCode() == null) {
                product.setProductCode(generateProductCode(request.getLoanType()));
            }
            product.setCreatedAt(LocalDateTime.now());
            product.setUpdatedAt(LocalDateTime.now());
            
            // Save product
            LoanProduct savedProduct = loanProductRepository.save(product);
            
            // Log audit
            auditLogService.logSystemConfigChange(
                "LOAN_PRODUCT_CREATED", 
                null, 
                savedProduct.getProductCode(), 
                createdBy, 
                null
            );
            
            log.info("Loan product created: {} by: {}", savedProduct.getProductCode(), createdBy.getEmail());
            return LoanProductMapper.toResponse(savedProduct);
            
        } catch (Exception e) {
            log.error("Error creating loan product: {}", e.getMessage());
            throw new ValidationException("Failed to create loan product: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse updateLoanProduct(Long productId, UpdateLoanProductRequest request, User updatedBy) {
        try {
            // Validate permissions
            if (!canModifyLoanProduct(productId, updatedBy)) {
                throw new ValidationException("Insufficient permissions to update loan product");
            }
            
            LoanProduct product = getLoanProductEntityById(productId);
            String oldConfig = product.getProductCode() + " - " + product.getCurrentInterestRate();
            
            // Validate update request
            if (!validateLoanProductUpdate(productId, request)) {
                throw new ValidationException("Invalid loan product update configuration");
            }
            
            // Update product fields
            updateProductFields(product, request);
            product.setUpdatedAt(LocalDateTime.now());
            
            // Save updated product
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            String newConfig = updatedProduct.getProductCode() + " - " + updatedProduct.getCurrentInterestRate();
            auditLogService.logSystemConfigChange(
                "LOAN_PRODUCT_UPDATED", 
                oldConfig, 
                newConfig, 
                updatedBy, 
                null
            );
            
            log.info("Loan product updated: {} by: {}", updatedProduct.getProductCode(), updatedBy.getEmail());
            return LoanProductMapper.toResponse(updatedProduct);
            
        } catch (Exception e) {
            log.error("Error updating loan product: {}", e.getMessage());
            throw new ValidationException("Failed to update loan product: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse activateLoanProduct(Long productId, User activatedBy) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            
            if (product.getIsActive()) {
                throw new ValidationException("Product is already active");
            }
            
            product.setIsActive(true);
            product.setUpdatedAt(LocalDateTime.now());
            
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            auditLogService.logSystemConfigChange(
                "LOAN_PRODUCT_ACTIVATED", 
                "false", 
                "true", 
                activatedBy, 
                null
            );
            
            log.info("Loan product activated: {} by: {}", product.getProductCode(), activatedBy.getEmail());
            return LoanProductMapper.toResponse(updatedProduct);
            
        } catch (Exception e) {
            log.error("Error activating loan product: {}", e.getMessage());
            throw new ValidationException("Failed to activate loan product: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse deactivateLoanProduct(Long productId, String reason, User deactivatedBy) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            
            if (!product.getIsActive()) {
                throw new ValidationException("Product is already inactive");
            }
            
            product.setIsActive(false);
            product.setUpdatedAt(LocalDateTime.now());
            
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            auditLogService.logSystemConfigChange(
                "LOAN_PRODUCT_DEACTIVATED", 
                "true", 
                "false - Reason: " + reason, 
                deactivatedBy, 
                null
            );
            
            log.info("Loan product deactivated: {} by: {}, Reason: {}", 
                product.getProductCode(), deactivatedBy.getEmail(), reason);
            return LoanProductMapper.toResponse(updatedProduct);
            
        } catch (Exception e) {
            log.error("Error deactivating loan product: {}", e.getMessage());
            throw new ValidationException("Failed to deactivate loan product: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteLoanProduct(Long productId, User deletedBy) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            String productCode = product.getProductCode();
            
            // Safety check: Warn about potential data integrity issues
            log.warn("HARD DELETE requested for loan product: {}. " +
                    "This will permanently remove the product from database.", productCode);
            
            // Log audit before deletion (since we won't be able to reference it after)
            auditLogService.logSystemConfigChange(
                "LOAN_PRODUCT_HARD_DELETED", 
                productCode, 
                "PERMANENTLY_DELETED", 
                deletedBy, 
                null
            );
            
            // Hard delete - permanently remove from database
            loanProductRepository.delete(product);
            
            log.warn("Loan product PERMANENTLY DELETED: {} by: {}", productCode, deletedBy.getEmail());
        } catch (ValidationException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            log.error("Error deleting loan product: {}", e.getMessage());
            throw new ValidationException("Failed to delete loan product: " + e.getMessage());
        }
    }
    
    @Override
    public String generateProductCode(LoanType loanType) {
        String prefix = getProductCodePrefix(loanType);
        int sequence = 1;
        String productCode;
        
        do {
            productCode = String.format("%s%03d", prefix, sequence);
            sequence++;
        } while (loanProductRepository.findByProductCode(productCode).isPresent());
        
        return productCode;
    }
    
    // ========== LOAN PRODUCT RETRIEVAL ==========
    
    @Override
    @Transactional(readOnly = true)
    public LoanProductResponse getLoanProductById(Long productId) {
        LoanProduct product = getLoanProductEntityById(productId);
        return LoanProductMapper.toResponse(product);
    }
    
    @Override
    @Transactional(readOnly = true)
    public LoanProduct getLoanProductEntityById(Long productId) {
        return loanProductRepository.findById(productId)
                .orElseThrow(() -> new ValidationException("Loan product not found with ID: " + productId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public LoanProductResponse getLoanProductByCode(String productCode) {
        Optional<LoanProduct> productOpt = loanProductRepository.findByProductCode(productCode);
        return productOpt.map(LoanProductMapper::toResponse).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getAllLoanProducts() {
        try {
            List<LoanProduct> products = loanProductRepository.findAll();
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving all loan products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoanProductResponse> getAllLoanProducts(Pageable pageable) {
        try {
            Page<LoanProduct> products = loanProductRepository.findAll(pageable);
            return products.map(LoanProductMapper::toResponse);
        } catch (Exception e) {
            log.error("Error retrieving paginated loan products: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getActiveLoanProducts() {
        try {
            List<LoanProduct> activeProducts = loanProductRepository.findAllActiveProducts();
            return activeProducts.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving active loan products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getLoanProductsByType(LoanType loanType) {
        try {
            List<LoanProduct> products = loanProductRepository.findByLoanType(loanType);
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loan products by type: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getActiveLoanProductsByType(LoanType loanType) {
        try {
            List<LoanProduct> products = loanProductRepository.findActiveProductsByType(loanType);
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving active loan products by type: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== INTEREST RATE MANAGEMENT ==========
    
    @Override
    public LoanProductResponse updateInterestRate(Long productId, BigDecimal newRate, User updatedBy) {
        try {
            if (!canUpdateInterestRates(updatedBy)) {
                throw new ValidationException("Insufficient permissions to update interest rates");
            }
            
            LoanProduct product = getLoanProductEntityById(productId);
            BigDecimal oldRate = product.getCurrentInterestRate();
            
            // Validate new rate
            if (!isValidInterestRate(newRate, product)) {
                throw new ValidationException("Invalid interest rate: " + newRate);
            }
            
            product.setCurrentInterestRate(newRate);
            product.setUpdatedAt(LocalDateTime.now());
            
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            auditLogService.logSystemConfigChange(
                "INTEREST_RATE_UPDATED", 
                oldRate.toString(), 
                newRate.toString(), 
                updatedBy, 
                null
            );
            
            log.info("Interest rate updated for product: {} from {} to {} by: {}", 
                product.getProductCode(), oldRate, newRate, updatedBy.getEmail());
            
            return LoanProductMapper.toResponse(updatedProduct);
        } catch (Exception e) {
            log.error("Error updating interest rate: {}", e.getMessage());
            throw new ValidationException("Failed to update interest rate: " + e.getMessage());
        }
    }
    
    @Override
    public List<LoanProductResponse> updateInterestRatesForType(LoanType loanType, BigDecimal newRate, User updatedBy) {
        try {
            if (!canUpdateInterestRates(updatedBy)) {
                throw new ValidationException("Insufficient permissions to update interest rates");
            }
            
            List<LoanProduct> products = loanProductRepository.findByLoanType(loanType);
            List<LoanProductResponse> updatedProducts = new ArrayList<>();
            
            for (LoanProduct product : products) {
                if (isValidInterestRate(newRate, product)) {
                    BigDecimal oldRate = product.getCurrentInterestRate();
                    product.setCurrentInterestRate(newRate);
                    product.setUpdatedAt(LocalDateTime.now());
                    
                    LoanProduct updated = loanProductRepository.save(product);
                    updatedProducts.add(LoanProductMapper.toResponse(updated));
                    
                    // Log audit for each product
                    auditLogService.logSystemConfigChange(
                        "BULK_INTEREST_RATE_UPDATE", 
                        product.getProductCode() + ": " + oldRate, 
                        product.getProductCode() + ": " + newRate, 
                        updatedBy, 
                        null
                    );
                }
            }
            
            log.info("Interest rates updated for {} products of type {} to {} by: {}", 
                updatedProducts.size(), loanType, newRate, updatedBy.getEmail());
            
            return updatedProducts;
        } catch (Exception e) {
            log.error("Error updating interest rates for type: {}", e.getMessage());
            throw new ValidationException("Failed to update interest rates for type: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getProductsByInterestRateRange(BigDecimal minRate, BigDecimal maxRate) {
        try {
            List<LoanProduct> products = loanProductRepository.findProductsByInterestRateRange(minRate, maxRate);
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving products by interest rate range: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getProductsByTypeOrderByRate(LoanType loanType) {
        try {
            List<LoanProduct> products = loanProductRepository.findProductsByTypeOrderByRate(loanType);
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving products by type ordered by rate: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== PRODUCT ELIGIBILITY & FILTERING ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getEligibleProductsForAmount(BigDecimal amount) {
        try {
            List<LoanProduct> products = loanProductRepository.findProductsByAmountRange(amount);
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving eligible products for amount: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getEligibleProductsForTenure(int tenureMonths) {
        try {
            List<LoanProduct> products = loanProductRepository.findProductsByTenureRange(tenureMonths);
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving eligible products for tenure: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getEligibleProducts(BigDecimal amount, int tenureMonths) {
        try {
            List<LoanProduct> amountEligible = loanProductRepository.findProductsByAmountRange(amount);
            List<LoanProduct> tenureEligible = loanProductRepository.findProductsByTenureRange(tenureMonths);
            
            // Find intersection
            List<LoanProduct> eligible = amountEligible.stream()
                    .filter(tenureEligible::contains)
                    .filter(LoanProduct::getIsActive)
                    .collect(Collectors.toList());
            
            return eligible.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving eligible products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getEligibleProductsForCustomer(Long customerId, BigDecimal requestedAmount, 
                                                                  int tenureMonths, BigDecimal monthlyIncome) {
        try {
            List<LoanProductResponse> eligibleProducts = getEligibleProducts(requestedAmount, tenureMonths);
            
            // Additional customer-specific filtering could be added here
            // For now, return basic eligibility
            return eligibleProducts.stream()
                    .filter(product -> {
                        // Basic income validation - EMI should not exceed 50% of income
                        BigDecimal emi = calculateEMIForProduct(product.getProductId(), requestedAmount, tenureMonths);
                        BigDecimal emiRatio = emi.divide(monthlyIncome, 4, RoundingMode.HALF_UP);
                        return emiRatio.compareTo(new BigDecimal("0.5")) <= 0;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving eligible products for customer: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isCustomerEligibleForProduct(Long customerId, Long productId, BigDecimal requestedAmount) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            
            // Check if product is active
            if (!product.getIsActive()) {
                return false;
            }
            
            // Check amount range
            if (requestedAmount.compareTo(product.getMinAmount()) < 0 || 
                requestedAmount.compareTo(product.getMaxAmount()) > 0) {
                return false;
            }
            
            // Additional customer-specific checks could be added here
            return true;
        } catch (Exception e) {
            log.error("Error checking customer eligibility for product: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== PRODUCT COMPARISON & ANALYSIS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> compareProductsByType(LoanType loanType) {
        try {
            List<LoanProduct> products = loanProductRepository.findActiveProductsByType(loanType);
            
            // Sort by interest rate for easy comparison
            products.sort(Comparator.comparing(LoanProduct::getCurrentInterestRate));
            
            return products.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error comparing products by type: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getBestProductsByRate(LoanType loanType, int limit) {
        try {
            List<LoanProduct> products = loanProductRepository.findProductsByTypeOrderByRate(loanType);
            
            return products.stream()
                    .filter(LoanProduct::getIsActive)
                    .limit(limit)
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting best products by rate: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getProductRecommendations(Long customerId, LoanType loanType, 
                                                             BigDecimal requestedAmount) {
        try {
            List<LoanProduct> products = loanProductRepository.findActiveProductsByType(loanType);
            
            // Filter by amount eligibility and sort by rate
            return products.stream()
                    .filter(p -> requestedAmount.compareTo(p.getMinAmount()) >= 0 && 
                               requestedAmount.compareTo(p.getMaxAmount()) <= 0)
                    .sorted(Comparator.comparing(LoanProduct::getCurrentInterestRate))
                    .limit(3) // Top 3 recommendations
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting product recommendations: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateEMIForProduct(Long productId, BigDecimal amount, int tenureMonths) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            return calculateEMI(amount, product.getCurrentInterestRate(), tenureMonths);
        } catch (Exception e) {
            log.error("Error calculating EMI for product: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalCostForProduct(Long productId, BigDecimal amount, int tenureMonths) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            BigDecimal emi = calculateEMI(amount, product.getCurrentInterestRate(), tenureMonths);
            BigDecimal totalEMI = emi.multiply(new BigDecimal(tenureMonths));
            return totalEMI.add(product.getProcessingFee());
        } catch (Exception e) {
            log.error("Error calculating total cost for product: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    // ========== PRODUCT VALIDATION ==========
    
    @Override
    public boolean validateLoanProduct(CreateLoanProductRequest request) {
        try {
            // Validate required fields
            if (request.getProductName() == null || request.getProductName().trim().isEmpty()) {
                throw new ValidationException("Product name is required");
            }
            
            if (request.getLoanType() == null) {
                throw new ValidationException("Loan type is required");
            }
            
            // Validate interest rates
            if (!validateInterestRateRanges(request.getMinInterestRate(), request.getMaxInterestRate(), request.getInterestRate())) {
                throw new ValidationException("Invalid interest rate configuration");
            }
            
            // Validate amounts
            if (!validateAmountRanges(request.getMinAmount(), request.getMaxAmount())) {
                throw new ValidationException("Invalid amount range configuration");
            }
            
            // Validate tenure
            if (!validateTenureRanges(request.getMinTenureMonths(), request.getMaxTenureMonths())) {
                throw new ValidationException("Invalid tenure range configuration");
            }
            
            // Validate processing fee
            if (request.getProcessingFee() != null && request.getProcessingFee().compareTo(MAX_PROCESSING_FEE) > 0) {
                throw new ValidationException("Processing fee exceeds maximum allowed amount");
            }
            
            return true;
        } catch (Exception e) {
            log.error("Loan product validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean validateLoanProductUpdate(Long productId, UpdateLoanProductRequest request) {
        try {
            LoanProduct existingProduct = getLoanProductEntityById(productId);
            
            // Validate interest rates if provided
            if (request.getInterestRate() != null) {
                BigDecimal minRate = request.getMinInterestRate() != null ? 
                    request.getMinInterestRate() : existingProduct.getMinInterestRate();
                BigDecimal maxRate = request.getMaxInterestRate() != null ? 
                    request.getMaxInterestRate() : existingProduct.getMaxInterestRate();
                
                if (!validateInterestRateRanges(minRate, maxRate, request.getInterestRate())) {
                    return false;
                }
            }
            
            // Validate amounts if provided
            if (request.getMinAmount() != null || request.getMaxAmount() != null) {
                BigDecimal minAmount = request.getMinAmount() != null ? 
                    request.getMinAmount() : existingProduct.getMinAmount();
                BigDecimal maxAmount = request.getMaxAmount() != null ? 
                    request.getMaxAmount() : existingProduct.getMaxAmount();
                
                if (!validateAmountRanges(minAmount, maxAmount)) {
                    return false;
                }
            }
            
            // Validate tenure if provided
            if (request.getMinTenureMonths() != null || request.getMaxTenureMonths() != null) {
                Integer minTenure = request.getMinTenureMonths() != null ? 
                    request.getMinTenureMonths() : existingProduct.getMinTenureMonths();
                Integer maxTenure = request.getMaxTenureMonths() != null ? 
                    request.getMaxTenureMonths() : existingProduct.getMaxTenureMonths();
                
                if (!validateTenureRanges(minTenure, maxTenure)) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            log.error("Loan product update validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isProductCodeUnique(String productCode) {
        try {
            return !loanProductRepository.findByProductCode(productCode.toUpperCase()).isPresent();
        } catch (Exception e) {
            log.error("Error checking product code uniqueness: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean validateInterestRateRanges(BigDecimal minRate, BigDecimal maxRate, BigDecimal currentRate) {
        try {
            // Validate individual rates
            if (minRate.compareTo(MIN_INTEREST_RATE) < 0 || minRate.compareTo(MAX_INTEREST_RATE) > 0) {
                return false;
            }
            
            if (maxRate.compareTo(MIN_INTEREST_RATE) < 0 || maxRate.compareTo(MAX_INTEREST_RATE) > 0) {
                return false;
            }
            
            if (currentRate.compareTo(MIN_INTEREST_RATE) < 0 || currentRate.compareTo(MAX_INTEREST_RATE) > 0) {
                return false;
            }
            
            // Validate ranges
            if (minRate.compareTo(maxRate) > 0) {
                return false;
            }
            
            if (currentRate.compareTo(minRate) < 0 || currentRate.compareTo(maxRate) > 0) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error validating interest rate ranges: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean validateAmountRanges(BigDecimal minAmount, BigDecimal maxAmount) {
        try {
            if (minAmount.compareTo(MIN_PRODUCT_AMOUNT) < 0) {
                return false;
            }
            
            if (minAmount.compareTo(maxAmount) > 0) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error validating amount ranges: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean validateTenureRanges(int minTenure, int maxTenure) {
        try {
            if (minTenure < MIN_TENURE_MONTHS || minTenure > MAX_TENURE_MONTHS) {
                return false;
            }
            
            if (maxTenure < MIN_TENURE_MONTHS || maxTenure > MAX_TENURE_MONTHS) {
                return false;
            }
            
            if (minTenure > maxTenure) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error validating tenure ranges: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== PRODUCT REPORTING & ANALYTICS ==========
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getProductUsageStatistics(Long productId) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            Map<String, Object> stats = new HashMap<>();
            
            stats.put("productId", productId);
            stats.put("productCode", product.getProductCode());
            stats.put("productName", product.getProductName());
            stats.put("isActive", product.getIsActive());
            stats.put("currentInterestRate", product.getCurrentInterestRate());
            
            // In a real implementation, you would query loan applications/disbursements
            stats.put("totalApplications", 0);
            stats.put("totalDisbursements", 0);
            stats.put("totalDisbursedAmount", BigDecimal.ZERO);
            
            return stats;
        } catch (Exception e) {
            log.error("Error getting product usage statistics: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getProductPerformanceReport(LoanType loanType) {
        try {
            List<LoanProduct> products = loanProductRepository.findByLoanType(loanType);
            
            Map<String, Object> report = new HashMap<>();
            report.put("loanType", loanType);
            report.put("totalProducts", products.size());
            report.put("activeProducts", products.stream().filter(LoanProduct::getIsActive).count());
            
            // Calculate average interest rate
            OptionalDouble avgRate = products.stream()
                    .filter(LoanProduct::getIsActive)
                    .mapToDouble(p -> p.getCurrentInterestRate().doubleValue())
                    .average();
            report.put("averageInterestRate", avgRate.isPresent() ? avgRate.getAsDouble() : 0.0);
            
            return report;
        } catch (Exception e) {
            log.error("Error getting product performance report: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLoanPortfolioByProducts() {
        try {
            List<LoanProduct> allProducts = loanProductRepository.findAll();
            
            Map<String, Object> portfolio = new HashMap<>();
            portfolio.put("totalProducts", allProducts.size());
            portfolio.put("activeProducts", allProducts.stream().filter(LoanProduct::getIsActive).count());
            
            // Group by loan type
            Map<LoanType, List<LoanProduct>> byType = allProducts.stream()
                    .collect(Collectors.groupingBy(LoanProduct::getLoanType));
            
            Map<String, Long> typeDistribution = new HashMap<>();
            for (Map.Entry<LoanType, List<LoanProduct>> entry : byType.entrySet()) {
                typeDistribution.put(entry.getKey().name(), (long) entry.getValue().size());
            }
            portfolio.put("distributionByType", typeDistribution);
            
            return portfolio;
        } catch (Exception e) {
            log.error("Error getting loan portfolio by products: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getActiveProductsSummary() {
        try {
            List<LoanProduct> activeProducts = loanProductRepository.findAllActiveProducts();
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalActiveProducts", activeProducts.size());
            
            // Group by type
            Map<LoanType, Long> byType = activeProducts.stream()
                    .collect(Collectors.groupingBy(LoanProduct::getLoanType, Collectors.counting()));
            summary.put("activeProductsByType", byType);
            
            // Interest rate statistics
            OptionalDouble minRate = activeProducts.stream()
                    .mapToDouble(p -> p.getCurrentInterestRate().doubleValue()).min();
            OptionalDouble maxRate = activeProducts.stream()
                    .mapToDouble(p -> p.getCurrentInterestRate().doubleValue()).max();
            OptionalDouble avgRate = activeProducts.stream()
                    .mapToDouble(p -> p.getCurrentInterestRate().doubleValue()).average();
            
            summary.put("minInterestRate", minRate.isPresent() ? minRate.getAsDouble() : 0.0);
            summary.put("maxInterestRate", maxRate.isPresent() ? maxRate.getAsDouble() : 0.0);
            summary.put("averageInterestRate", avgRate.isPresent() ? avgRate.getAsDouble() : 0.0);
            
            return summary;
        } catch (Exception e) {
            log.error("Error getting active products summary: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getMostPopularProducts(int limit) {
        try {
            // For now, return active products sorted by interest rate
            // In real implementation, this would be based on application/disbursement statistics
            List<LoanProduct> products = loanProductRepository.findAllActiveProducts();
            
            return products.stream()
                    .sorted(Comparator.comparing(LoanProduct::getCurrentInterestRate))
                    .limit(limit)
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting most popular products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== PRODUCT CONFIGURATION ==========
    
    @Override
    public LoanProductResponse updateProcessingFee(Long productId, BigDecimal newFee, User updatedBy) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            BigDecimal oldFee = product.getProcessingFee();
            
            if (newFee.compareTo(MAX_PROCESSING_FEE) > 0) {
                throw new ValidationException("Processing fee exceeds maximum allowed amount");
            }
            
            product.setProcessingFee(newFee);
            product.setUpdatedAt(LocalDateTime.now());
            
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            auditLogService.logSystemConfigChange(
                "PROCESSING_FEE_UPDATED", 
                oldFee.toString(), 
                newFee.toString(), 
                updatedBy, 
                null
            );
            
            return LoanProductMapper.toResponse(updatedProduct);
        } catch (Exception e) {
            log.error("Error updating processing fee: {}", e.getMessage());
            throw new ValidationException("Failed to update processing fee: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse updateAmountLimits(Long productId, BigDecimal minAmount, BigDecimal maxAmount, User updatedBy) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            
            if (!validateAmountRanges(minAmount, maxAmount)) {
                throw new ValidationException("Invalid amount range");
            }
            
            String oldLimits = product.getMinAmount() + " - " + product.getMaxAmount();
            
            product.setMinAmount(minAmount);
            product.setMaxAmount(maxAmount);
            product.setUpdatedAt(LocalDateTime.now());
            
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            String newLimits = minAmount + " - " + maxAmount;
            auditLogService.logSystemConfigChange(
                "AMOUNT_LIMITS_UPDATED", 
                oldLimits, 
                newLimits, 
                updatedBy, 
                null
            );
            
            return LoanProductMapper.toResponse(updatedProduct);
        } catch (Exception e) {
            log.error("Error updating amount limits: {}", e.getMessage());
            throw new ValidationException("Failed to update amount limits: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse updateTenureLimits(Long productId, int minTenure, int maxTenure, User updatedBy) {
        try {
            LoanProduct product = getLoanProductEntityById(productId);
            
            if (!validateTenureRanges(minTenure, maxTenure)) {
                throw new ValidationException("Invalid tenure range");
            }
            
            String oldLimits = product.getMinTenureMonths() + " - " + product.getMaxTenureMonths();
            
            product.setMinTenureMonths(minTenure);
            product.setMaxTenureMonths(maxTenure);
            product.setUpdatedAt(LocalDateTime.now());
            
            LoanProduct updatedProduct = loanProductRepository.save(product);
            
            // Log audit
            String newLimits = minTenure + " - " + maxTenure;
            auditLogService.logSystemConfigChange(
                "TENURE_LIMITS_UPDATED", 
                oldLimits, 
                newLimits, 
                updatedBy, 
                null
            );
            
            return LoanProductMapper.toResponse(updatedProduct);
        } catch (Exception e) {
            log.error("Error updating tenure limits: {}", e.getMessage());
            throw new ValidationException("Failed to update tenure limits: " + e.getMessage());
        }
    }
    
    @Override
    public List<LoanProductResponse> bulkUpdateProducts(List<Long> productIds, UpdateLoanProductRequest request, User updatedBy) {
        try {
            List<LoanProductResponse> updatedProducts = new ArrayList<>();
            
            for (Long productId : productIds) {
                try {
                    LoanProductResponse updated = updateLoanProduct(productId, request, updatedBy);
                    updatedProducts.add(updated);
                } catch (Exception e) {
                    log.warn("Failed to update product {}: {}", productId, e.getMessage());
                }
            }
            
            log.info("Bulk updated {} products by: {}", updatedProducts.size(), updatedBy.getEmail());
            return updatedProducts;
        } catch (Exception e) {
            log.error("Error in bulk update products: {}", e.getMessage());
            throw new ValidationException("Failed to bulk update products: " + e.getMessage());
        }
    }
    
    // ========== PRODUCT LIFECYCLE MANAGEMENT ==========
    
    @Override
    public LoanProductResponse archiveProduct(Long productId, String reason, User archivedBy) {
        try {
            return deactivateLoanProduct(productId, "Archived - " + reason, archivedBy);
        } catch (Exception e) {
            log.error("Error archiving product: {}", e.getMessage());
            throw new ValidationException("Failed to archive product: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse cloneProduct(Long productId, CreateLoanProductRequest modifications, User createdBy) {
        try {
            LoanProduct originalProduct = getLoanProductEntityById(productId);
            
            // Create new product based on original
            CreateLoanProductRequest cloneRequest = buildCloneRequest(originalProduct, modifications);
            
            return createLoanProduct(cloneRequest, createdBy);
        } catch (Exception e) {
            log.error("Error cloning product: {}", e.getMessage());
            throw new ValidationException("Failed to clone product: " + e.getMessage());
        }
    }
    
    @Override
    public LoanProductResponse importProductFromTemplate(String templateName, CreateLoanProductRequest customizations, User createdBy) {
        try {
            // For now, this is a placeholder - in real implementation, you'd have predefined templates
            CreateLoanProductRequest templateRequest = getTemplateByName(templateName);
            if (templateRequest == null) {
                throw new ValidationException("Template not found: " + templateName);
            }
            
            // Apply customizations
            applyCustomizations(templateRequest, customizations);
            
            return createLoanProduct(templateRequest, createdBy);
        } catch (Exception e) {
            log.error("Error importing product from template: {}", e.getMessage());
            throw new ValidationException("Failed to import product from template: " + e.getMessage());
        }
    }
    
    // ========== SYSTEM INTEGRATION ==========
    
    @Override
    @Transactional
    public void updateRatesFromSystemConfig() {
        try {
            // This would integrate with SystemConfigService to get current rates
            // For now, this is a placeholder
            log.info("Updating product rates from system configuration");
            
            List<LoanProduct> products = loanProductRepository.findByIsActive(true);
            for (LoanProduct product : products) {
                // In real implementation, fetch rate from SystemConfig based on loan type
                // product.setCurrentInterestRate(systemConfigService.getRate(product.getLoanType()));
                // loanProductRepository.save(product);
            }
        } catch (Exception e) {
            log.error("Error updating rates from system config: {}", e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public void synchronizeWithMarketRates() {
        try {
            // This would integrate with external market rate APIs
            log.info("Synchronizing product rates with market rates");
            
            // Placeholder for market rate synchronization
        } catch (Exception e) {
            log.error("Error synchronizing with market rates: {}", e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getProductsRequiringRateUpdates() {
        try {
            // For now, return empty list
            // In real implementation, this would check last update times, market rate changes, etc.
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error getting products requiring rate updates: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== SEARCH & FILTERING ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> searchProducts(String searchTerm) {
        try {
            List<LoanProduct> allProducts = loanProductRepository.findAll();
            
            return allProducts.stream()
                    .filter(p -> p.getProductName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                               p.getProductCode().toLowerCase().contains(searchTerm.toLowerCase()) ||
                               (p.getDescription() != null && p.getDescription().toLowerCase().contains(searchTerm.toLowerCase())))
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> filterProducts(LoanType loanType, BigDecimal minRate, BigDecimal maxRate, 
                                                   Boolean isActive, BigDecimal minAmount, BigDecimal maxAmount) {
        try {
            List<LoanProduct> products = loanProductRepository.findAll();
            
            return products.stream()
                    .filter(p -> loanType == null || p.getLoanType() == loanType)
                    .filter(p -> isActive == null || p.getIsActive().equals(isActive))
                    .filter(p -> minRate == null || p.getCurrentInterestRate().compareTo(minRate) >= 0)
                    .filter(p -> maxRate == null || p.getCurrentInterestRate().compareTo(maxRate) <= 0)
                    .filter(p -> minAmount == null || p.getMaxAmount().compareTo(minAmount) >= 0)
                    .filter(p -> maxAmount == null || p.getMinAmount().compareTo(maxAmount) <= 0)
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error filtering products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getFeaturedProducts() {
        try {
            // Return top 3 products with lowest interest rates from each type
            List<LoanProduct> featured = new ArrayList<>();
            
            for (LoanType loanType : LoanType.values()) {
                List<LoanProduct> typeProducts = loanProductRepository.findActiveProductsByType(loanType);
                typeProducts.stream()
                        .sorted(Comparator.comparing(LoanProduct::getCurrentInterestRate))
                        .limit(1)
                        .forEach(featured::add);
            }
            
            return featured.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting featured products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getOnlineApplicationProducts() {
        try {
            List<LoanProduct> activeProducts = loanProductRepository.findAllActiveProducts();
            
            return activeProducts.stream()
                    .map(LoanProductMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting online application products: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== PERMISSION & ACCESS CONTROL ==========
    
    @Override
    public boolean canCreateLoanProduct(User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.LOAN_MANAGER ||
               user.getRole() == UserRole.IT_PERSONNEL;
    }
    
    @Override
    public boolean canModifyLoanProduct(Long productId, User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.LOAN_MANAGER ||
               user.getRole() == UserRole.IT_PERSONNEL;
    }
    
    @Override
    public boolean canManageProductStatus(User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.LOAN_MANAGER;
    }
    
    @Override
    public boolean canUpdateInterestRates(User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.IT_PERSONNEL;
    }
    
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private void updateProductFields(LoanProduct product, UpdateLoanProductRequest request) {
        if (request.getProductName() != null) {
            product.setProductName(request.getProductName());
        }
        if (request.getInterestRate() != null) {
            product.setCurrentInterestRate(request.getInterestRate());
        }
        if (request.getMinInterestRate() != null) {
            product.setMinInterestRate(request.getMinInterestRate());
        }
        if (request.getMaxInterestRate() != null) {
            product.setMaxInterestRate(request.getMaxInterestRate());
        }
        if (request.getMinAmount() != null) {
            product.setMinAmount(request.getMinAmount());
        }
        if (request.getMaxAmount() != null) {
            product.setMaxAmount(request.getMaxAmount());
        }
        if (request.getMinTenureMonths() != null) {
            product.setMinTenureMonths(request.getMinTenureMonths());
        }
        if (request.getMaxTenureMonths() != null) {
            product.setMaxTenureMonths(request.getMaxTenureMonths());
        }
        if (request.getProcessingFee() != null) {
            product.setProcessingFee(request.getProcessingFee());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getIsActive() != null) {
            product.setIsActive(request.getIsActive());
        }
    }
    
    private String getProductCodePrefix(LoanType loanType) {
        switch (loanType) {
            case HOME_LOAN: return "HL";
            case PERSONAL_LOAN: return "PL";
            case CAR_LOAN: return "VL";
            case BUSINESS_LOAN: return "BL";
            default: return "LP";
        }
    }
    
    private boolean isValidInterestRate(BigDecimal rate, LoanProduct product) {
        return rate.compareTo(product.getMinInterestRate()) >= 0 && 
               rate.compareTo(product.getMaxInterestRate()) <= 0 &&
               rate.compareTo(MIN_INTEREST_RATE) >= 0 &&
               rate.compareTo(MAX_INTEREST_RATE) <= 0;
    }
    
    private BigDecimal calculateEMI(BigDecimal principalAmount, BigDecimal interestRate, int tenureMonths) {
        try {
            // Convert annual interest rate to monthly rate
            BigDecimal monthlyRate = interestRate.divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
            
            // EMI formula: P * r * (1 + r)^n / ((1 + r)^n - 1)
            BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
            BigDecimal onePlusRPowerN = onePlusR.pow(tenureMonths);
            
            BigDecimal numerator = principalAmount.multiply(monthlyRate).multiply(onePlusRPowerN);
            BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
            
            return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("Error calculating EMI: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    private CreateLoanProductRequest buildCloneRequest(LoanProduct originalProduct, CreateLoanProductRequest modifications) {
        CreateLoanProductRequest cloneRequest = new CreateLoanProductRequest();
        
        // Copy from original
        cloneRequest.setProductName(originalProduct.getProductName() + " - Copy");
        cloneRequest.setLoanType(originalProduct.getLoanType());
        cloneRequest.setInterestRate(originalProduct.getCurrentInterestRate());
        cloneRequest.setMinInterestRate(originalProduct.getMinInterestRate());
        cloneRequest.setMaxInterestRate(originalProduct.getMaxInterestRate());
        cloneRequest.setMinAmount(originalProduct.getMinAmount());
        cloneRequest.setMaxAmount(originalProduct.getMaxAmount());
        cloneRequest.setMinTenureMonths(originalProduct.getMinTenureMonths());
        cloneRequest.setMaxTenureMonths(originalProduct.getMaxTenureMonths());
        cloneRequest.setProcessingFee(originalProduct.getProcessingFee());
        cloneRequest.setDescription(originalProduct.getDescription());
        cloneRequest.setIsActive(false); // New cloned products start as inactive
        
        // Apply modifications
        if (modifications.getProductName() != null) {
            cloneRequest.setProductName(modifications.getProductName());
        }
        if (modifications.getInterestRate() != null) {
            cloneRequest.setInterestRate(modifications.getInterestRate());
        }
        if (modifications.getMinAmount() != null) {
            cloneRequest.setMinAmount(modifications.getMinAmount());
        }
        if (modifications.getMaxAmount() != null) {
            cloneRequest.setMaxAmount(modifications.getMaxAmount());
        }
        // Apply other modifications as needed...
        
        return cloneRequest;
    }
    
    private CreateLoanProductRequest getTemplateByName(String templateName) {
        // Predefined templates for common loan products
        switch (templateName.toUpperCase()) {
            case "BASIC_HOME_LOAN":
                return CreateLoanProductRequest.builder()
                        .productName("Basic Home Loan")
                        .loanType(LoanType.HOME_LOAN)
                        .interestRate(new BigDecimal("8.5"))
                        .minInterestRate(new BigDecimal("7.0"))
                        .maxInterestRate(new BigDecimal("12.0"))
                        .minAmount(new BigDecimal("500000"))
                        .maxAmount(new BigDecimal("50000000"))
                        .minTenureMonths(60)
                        .maxTenureMonths(360)
                        .processingFee(new BigDecimal("5000"))
                        .description("Standard home loan for residential properties")
                        .isActive(false)
                        .build();
                        
            case "PERSONAL_LOAN_STANDARD":
                return CreateLoanProductRequest.builder()
                        .productName("Personal Loan Standard")
                        .loanType(LoanType.PERSONAL_LOAN)
                        .interestRate(new BigDecimal("12.0"))
                        .minInterestRate(new BigDecimal("10.0"))
                        .maxInterestRate(new BigDecimal("18.0"))
                        .minAmount(new BigDecimal("50000"))
                        .maxAmount(new BigDecimal("2000000"))
                        .minTenureMonths(12)
                        .maxTenureMonths(84)
                        .processingFee(new BigDecimal("2000"))
                        .description("Standard personal loan for various purposes")
                        .isActive(false)
                        .build();
                        
            case "VEHICLE_LOAN_AUTO":
                return CreateLoanProductRequest.builder()
                        .productName("Auto Loan Standard")
                        .loanType(LoanType.CAR_LOAN)
                        .interestRate(new BigDecimal("9.5"))
                        .minInterestRate(new BigDecimal("8.0"))
                        .maxInterestRate(new BigDecimal("14.0"))
                        .minAmount(new BigDecimal("200000"))
                        .maxAmount(new BigDecimal("8000000"))
                        .minTenureMonths(12)
                        .maxTenureMonths(84)
                        .processingFee(new BigDecimal("3000"))
                        .description("Standard auto loan for new and used vehicles")
                        .isActive(false)
                        .build();
                        
            default:
                return null;
        }
    }
    
    private void applyCustomizations(CreateLoanProductRequest template, CreateLoanProductRequest customizations) {
        if (customizations.getProductName() != null) {
            template.setProductName(customizations.getProductName());
        }
        if (customizations.getInterestRate() != null) {
            template.setInterestRate(customizations.getInterestRate());
        }
        if (customizations.getMinAmount() != null) {
            template.setMinAmount(customizations.getMinAmount());
        }
        if (customizations.getMaxAmount() != null) {
            template.setMaxAmount(customizations.getMaxAmount());
        }
        if (customizations.getMinTenureMonths() != null) {
            template.setMinTenureMonths(customizations.getMinTenureMonths());
        }
        if (customizations.getMaxTenureMonths() != null) {
            template.setMaxTenureMonths(customizations.getMaxTenureMonths());
        }
        if (customizations.getProcessingFee() != null) {
            template.setProcessingFee(customizations.getProcessingFee());
        }
        if (customizations.getDescription() != null) {
            template.setDescription(customizations.getDescription());
        }
        if (customizations.getIsActive() != null) {
            template.setIsActive(customizations.getIsActive());
        }
    }
}