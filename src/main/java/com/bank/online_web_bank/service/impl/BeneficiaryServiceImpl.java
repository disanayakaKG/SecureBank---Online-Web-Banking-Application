package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.AddBeneficiaryRequest;
import com.bank.online_web_bank.dto.request.UpdateBeneficiaryRequest;
import com.bank.online_web_bank.dto.response.BeneficiaryResponse;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.Beneficiary;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.BeneficiaryStatus;
import com.bank.online_web_bank.enums.BeneficiaryType;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.mapper.BeneficiaryMapper;
import com.bank.online_web_bank.repository.AccountRepository;
import com.bank.online_web_bank.repository.BeneficiaryRepository;
import com.bank.online_web_bank.service.BeneficiaryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BeneficiaryServiceImpl implements BeneficiaryService {

    @Autowired
    private BeneficiaryRepository beneficiaryRepository;

    @Autowired
    private AccountRepository accountRepository;

    // Configuration constants
    private static final int MAX_BENEFICIARIES_PER_USER = 50;
    private static final int DEFAULT_RECENT_LIMIT = 5;
    private static final int DEFAULT_FREQUENT_LIMIT = 10;

    // ========== BENEFICIARY CREATION & MANAGEMENT ==========

    @Override
    public BeneficiaryResponse addBeneficiary(AddBeneficiaryRequest request, User user) {
        // Validate request
        if (!BeneficiaryMapper.isValidBeneficiaryRequest(request)) {
            throw new ValidationException("Invalid beneficiary request");
        }

        // Check if user has reached maximum beneficiaries limit
        if (getUserBeneficiaryCount(user) >= MAX_BENEFICIARIES_PER_USER) {
            throw new ValidationException("Maximum beneficiaries limit reached");
        }

        // Check if beneficiary already exists
        if (beneficiaryExists(user, request.getBeneficiaryAccountNumber(), request.getBankName())) {
            throw new ValidationException("Beneficiary already exists");
        }

        // Check nickname uniqueness if provided
        if (request.getNickname() != null && !isNicknameUnique(user, request.getNickname(), null)) {
            throw new ValidationException("Nickname already exists");
        }

        // Create beneficiary entity
        Beneficiary beneficiary = BeneficiaryMapper.toEntity(request, user);

        // Save beneficiary
        Beneficiary savedBeneficiary = beneficiaryRepository.save(beneficiary);

        return BeneficiaryMapper.toResponse(savedBeneficiary);
    }

    @Override
    public BeneficiaryResponse updateBeneficiary(Long beneficiaryId, UpdateBeneficiaryRequest request, User user) {
        Beneficiary beneficiary = getBeneficiaryEntityById(beneficiaryId);

        // Validate user access
        if (!canUserAccessBeneficiary(beneficiaryId, user)) {
            throw new ValidationException("Access denied to beneficiary");
        }

        // Check nickname uniqueness if being updated
        if (request.getNickname() != null && !isNicknameUnique(user, request.getNickname(), beneficiaryId)) {
            throw new ValidationException("Nickname already exists");
        }

        // Update beneficiary entity
        BeneficiaryMapper.updateEntity(beneficiary, request);

        // Save updated beneficiary
        Beneficiary updatedBeneficiary = beneficiaryRepository.save(beneficiary);

        return BeneficiaryMapper.toResponse(updatedBeneficiary);
    }

    @Override
    public boolean deleteBeneficiary(Long beneficiaryId, User user) {
        Beneficiary beneficiary = getBeneficiaryEntityById(beneficiaryId);

        // Validate user access
        if (!canUserAccessBeneficiary(beneficiaryId, user)) {
            throw new ValidationException("Access denied to beneficiary");
        }

        // Delete beneficiary
        beneficiaryRepository.delete(beneficiary);
        return true;
    }

    @Override
    public BeneficiaryResponse updateBeneficiaryStatus(Long beneficiaryId, BeneficiaryStatus status, User user) {
        Beneficiary beneficiary = getBeneficiaryEntityById(beneficiaryId);

        // Validate user access
        if (!canUserAccessBeneficiary(beneficiaryId, user)) {
            throw new ValidationException("Access denied to beneficiary");
        }

        // Update status using mapper helper
        BeneficiaryMapper.updateStatus(beneficiary, status);

        // Save updated beneficiary
        Beneficiary updatedBeneficiary = beneficiaryRepository.save(beneficiary);

        return BeneficiaryMapper.toResponse(updatedBeneficiary);
    }

    // ========== BENEFICIARY RETRIEVAL ==========

    @Override
    @Transactional(readOnly = true)
    public BeneficiaryResponse getBeneficiaryById(Long beneficiaryId) {
        Beneficiary beneficiary = getBeneficiaryEntityById(beneficiaryId);
        return BeneficiaryMapper.toResponse(beneficiary);
    }

    @Override
    @Transactional(readOnly = true)
    public Beneficiary getBeneficiaryEntityById(Long beneficiaryId) {
        return beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new ValidationException("Beneficiary not found with ID: " + beneficiaryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getUserBeneficiaries(User user) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserOrderByCreatedAtDesc(user);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getActiveBeneficiaries(User user) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndStatusOrderByBeneficiaryNameAsc(user, BeneficiaryStatus.ACTIVE);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getBeneficiariesByStatus(User user, BeneficiaryStatus status) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndStatusOrderByBeneficiaryNameAsc(user, status);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getBeneficiariesByType(User user, BeneficiaryType type) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndBeneficiaryTypeOrderByBeneficiaryNameAsc(user, type);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BeneficiaryResponse> getUserBeneficiaries(User user, Pageable pageable) {
        Page<Beneficiary> beneficiaries = beneficiaryRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        return beneficiaries.map(BeneficiaryMapper::toResponse);
    }

    // ========== BENEFICIARY SEARCH ==========

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> searchBeneficiaries(User user, String searchTerm) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndSearch(user, searchTerm);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BeneficiaryResponse> searchBeneficiariesWithFilters(User user, BeneficiaryStatus status,
                                                                    BeneficiaryType type, String bankName,
                                                                    String searchTerm, Pageable pageable) {
        Page<Beneficiary> beneficiaries = beneficiaryRepository.findWithFilters(
                user, status, type, bankName, searchTerm, pageable);
        return beneficiaries.map(BeneficiaryMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BeneficiaryResponse getBeneficiaryByNickname(User user, String nickname) {
        Beneficiary beneficiary = beneficiaryRepository.findByUserAndNicknameIgnoreCase(user, nickname)
                .orElse(null);
        return beneficiary != null ? BeneficiaryMapper.toResponse(beneficiary) : null;
    }

    // ========== BENEFICIARY VALIDATION ==========

    @Override
    @Transactional(readOnly = true)
    public boolean beneficiaryExists(User user, String accountNumber, String bankName) {
        return beneficiaryRepository.existsByUserAndAccountAndBank(user, accountNumber, bankName);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isNicknameUnique(User user, String nickname, Long excludeBeneficiaryId) {
        if (excludeBeneficiaryId == null) {
            return !beneficiaryRepository.findByUserAndNicknameIgnoreCase(user, nickname).isPresent();
        } else {
            return !beneficiaryRepository.existsByUserAndNicknameIgnoreCaseAndBeneficiaryIdNot(
                    user, nickname, excludeBeneficiaryId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canUserAccessBeneficiary(Long beneficiaryId, User user) {
        Beneficiary beneficiary = getBeneficiaryEntityById(beneficiaryId);

        // Customer can only access their own beneficiaries
        if (user.getRole() == UserRole.CUSTOMER) {
            return beneficiary.getUser().getUserId().equals(user.getUserId());
        }

        // Staff can access all beneficiaries
        return user.getRole() == UserRole.CASHIER ||
                user.getRole() == UserRole.BANK_MANAGER ||
                user.getRole() == UserRole.IT_PERSONNEL ||
                user.getRole() == UserRole.CUSTOMER_SUPPORT;
    }

    // ========== BENEFICIARY USAGE TRACKING ==========

    @Override
    public void markBeneficiaryAsUsed(Long beneficiaryId, User user) {
        Beneficiary beneficiary = getBeneficiaryEntityById(beneficiaryId);

        // Validate user access
        if (!canUserAccessBeneficiary(beneficiaryId, user)) {
            return; // Silently ignore unauthorized access attempts
        }

        // Update last used timestamp using mapper helper
        BeneficiaryMapper.markAsUsed(beneficiary);
        beneficiaryRepository.save(beneficiary);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getRecentlyUsedBeneficiaries(User user, int limit) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndLastUsedAtIsNotNullOrderByLastUsedAtDesc(user);
        return beneficiaries.stream()
                .limit(Math.max(limit, DEFAULT_RECENT_LIMIT))
                .map(BeneficiaryMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getFrequentlyUsedBeneficiaries(User user, int limit) {
        // Note: This is a simplified implementation
        // In a real system, you'd track usage frequency
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndLastUsedAtIsNotNullOrderByLastUsedAtDesc(user);
        return beneficiaries.stream()
                .limit(Math.max(limit, DEFAULT_FREQUENT_LIMIT))
                .map(BeneficiaryMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    // ========== BANK INFORMATION ==========

    @Override
    @Transactional(readOnly = true)
    public List<String> getExternalBanksByUser(User user) {
        return beneficiaryRepository.findDistinctExternalBanksByUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getBeneficiariesByBank(User user, String bankName) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndBankNameContainingIgnoreCaseAndStatusOrderByBeneficiaryNameAsc(
                user, bankName, BeneficiaryStatus.ACTIVE);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ========== BULK OPERATIONS ==========

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getBeneficiariesByIds(User user, List<Long> beneficiaryIds) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndBeneficiaryIdIn(user, beneficiaryIds);
        return beneficiaries.stream()
                .map(BeneficiaryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public int bulkUpdateBeneficiaryStatus(User user, List<Long> beneficiaryIds, BeneficiaryStatus status) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserAndBeneficiaryIdIn(user, beneficiaryIds);

        int updatedCount = 0;
        for (Beneficiary beneficiary : beneficiaries) {
            BeneficiaryMapper.updateStatus(beneficiary, status);
            beneficiaryRepository.save(beneficiary);
            updatedCount++;
        }

        return updatedCount;
    }

    // ========== ACCOUNT VALIDATION ==========

    @Override
    public InternalAccountDetails validateInternalAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return null;
        }

        // Find account by account number
        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber.trim());
        
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            
            // Get account holder name
            String accountHolderName = account.getUser().getFirstName() + " " + account.getUser().getLastName();
            
            return new InternalAccountDetails(
                account.getAccountNumber(),
                accountHolderName,
                account.getAccountType().getDisplayName(),
                account.getStatus().isActive()
            );
        }
        
        return null;
    }

    @Override
    public boolean isInternalAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return false;
        }
        return accountRepository.existsByAccountNumber(accountNumber.trim());
    }

    // ========== PRIVATE HELPER METHODS ==========

    private long getUserBeneficiaryCount(User user) {
        return beneficiaryRepository.countByUser(user);
    }
}