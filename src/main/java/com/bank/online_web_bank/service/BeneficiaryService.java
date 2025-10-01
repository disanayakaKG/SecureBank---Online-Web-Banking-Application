package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.AddBeneficiaryRequest;
import com.bank.online_web_bank.dto.request.UpdateBeneficiaryRequest;
import com.bank.online_web_bank.dto.response.BeneficiaryResponse;
import com.bank.online_web_bank.entity.Beneficiary;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.BeneficiaryStatus;
import com.bank.online_web_bank.enums.BeneficiaryType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BeneficiaryService {

    // ========== BENEFICIARY CREATION & MANAGEMENT ==========
    BeneficiaryResponse addBeneficiary(AddBeneficiaryRequest request, User user);

    BeneficiaryResponse updateBeneficiary(Long beneficiaryId, UpdateBeneficiaryRequest request, User user);

    boolean deleteBeneficiary(Long beneficiaryId, User user);

    BeneficiaryResponse updateBeneficiaryStatus(Long beneficiaryId, BeneficiaryStatus status, User user);

    // ========== BENEFICIARY RETRIEVAL ==========

    BeneficiaryResponse getBeneficiaryById(Long beneficiaryId);

    Beneficiary getBeneficiaryEntityById(Long beneficiaryId);

    List<BeneficiaryResponse> getUserBeneficiaries(User user);

    List<BeneficiaryResponse> getActiveBeneficiaries(User user);

    List<BeneficiaryResponse> getBeneficiariesByStatus(User user, BeneficiaryStatus status);

    List<BeneficiaryResponse> getBeneficiariesByType(User user, BeneficiaryType type);

    Page<BeneficiaryResponse> getUserBeneficiaries(User user, Pageable pageable);

    // ========== BENEFICIARY SEARCH ==========

    List<BeneficiaryResponse> searchBeneficiaries(User user, String searchTerm);

    Page<BeneficiaryResponse> searchBeneficiariesWithFilters(User user, BeneficiaryStatus status,
                                                             BeneficiaryType type, String bankName,
                                                             String searchTerm, Pageable pageable);

    BeneficiaryResponse getBeneficiaryByNickname(User user, String nickname);

    // ========== BENEFICIARY VALIDATION ==========

    boolean beneficiaryExists(User user, String accountNumber, String bankName);

    boolean isNicknameUnique(User user, String nickname, Long excludeBeneficiaryId);

    boolean canUserAccessBeneficiary(Long beneficiaryId, User user);

    // ========== BENEFICIARY USAGE TRACKING ==========

    void markBeneficiaryAsUsed(Long beneficiaryId, User user);

    List<BeneficiaryResponse> getRecentlyUsedBeneficiaries(User user, int limit);

    List<BeneficiaryResponse> getFrequentlyUsedBeneficiaries(User user, int limit);

    // ========== BANK INFORMATION ==========

    List<String> getExternalBanksByUser(User user);

    List<BeneficiaryResponse> getBeneficiariesByBank(User user, String bankName);

    // ========== BULK OPERATIONS ==========

    List<BeneficiaryResponse> getBeneficiariesByIds(User user, List<Long> beneficiaryIds);

    int bulkUpdateBeneficiaryStatus(User user, List<Long> beneficiaryIds, BeneficiaryStatus status);

    // ========== ACCOUNT VALIDATION ==========

    InternalAccountDetails validateInternalAccount(String accountNumber);

    boolean isInternalAccount(String accountNumber);

    // Inner class for internal account details
    class InternalAccountDetails {
        private String accountNumber;
        private String accountHolderName;
        private String accountType;
        private boolean isActive;

        public InternalAccountDetails(String accountNumber, String accountHolderName, String accountType, boolean isActive) {
            this.accountNumber = accountNumber;
            this.accountHolderName = accountHolderName;
            this.accountType = accountType;
            this.isActive = isActive;
        }

        // Getters
        public String getAccountNumber() { return accountNumber; }
        public String getAccountHolderName() { return accountHolderName; }
        public String getAccountType() { return accountType; }
        public boolean isActive() { return isActive; }

        // Setters
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }
        public void setAccountType(String accountType) { this.accountType = accountType; }
        public void setActive(boolean active) { isActive = active; }
    }
}