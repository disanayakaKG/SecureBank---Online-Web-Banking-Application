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

    /**
     * Add new beneficiary
     * @param request Beneficiary details
     * @param user User adding the beneficiary
     * @return BeneficiaryResponse
     */
    BeneficiaryResponse addBeneficiary(AddBeneficiaryRequest request, User user);

    /**
     * Update beneficiary details
     * @param beneficiaryId Beneficiary ID
     * @param request Update details
     * @param user User making the update
     * @return Updated BeneficiaryResponse
     */
    BeneficiaryResponse updateBeneficiary(Long beneficiaryId, UpdateBeneficiaryRequest request, User user);

    /**
     * Delete beneficiary
     * @param beneficiaryId Beneficiary ID
     * @param user User deleting the beneficiary
     * @return true if deleted successfully
     */
    boolean deleteBeneficiary(Long beneficiaryId, User user);

    /**
     * Update beneficiary status
     * @param beneficiaryId Beneficiary ID
     * @param status New status
     * @param user User updating status
     * @return Updated BeneficiaryResponse
     */
    BeneficiaryResponse updateBeneficiaryStatus(Long beneficiaryId, BeneficiaryStatus status, User user);

    // ========== BENEFICIARY RETRIEVAL ==========

    /**
     * Get beneficiary by ID
     * @param beneficiaryId Beneficiary ID
     * @return BeneficiaryResponse or null if not found
     */
    BeneficiaryResponse getBeneficiaryById(Long beneficiaryId);

    /**
     * Get beneficiary entity by ID (for internal service use)
     * @param beneficiaryId Beneficiary ID
     * @return Beneficiary entity
     */
    Beneficiary getBeneficiaryEntityById(Long beneficiaryId);

    /**
     * Get all beneficiaries for user
     * @param user User entity
     * @return List of user's beneficiaries
     */
    List<BeneficiaryResponse> getUserBeneficiaries(User user);

    /**
     * Get active beneficiaries for user
     * @param user User entity
     * @return List of active beneficiaries
     */
    List<BeneficiaryResponse> getActiveBeneficiaries(User user);

    /**
     * Get beneficiaries by status
     * @param user User entity
     * @param status Beneficiary status
     * @return List of beneficiaries with specified status
     */
    List<BeneficiaryResponse> getBeneficiariesByStatus(User user, BeneficiaryStatus status);

    /**
     * Get beneficiaries by type
     * @param user User entity
     * @param type Beneficiary type
     * @return List of beneficiaries with specified type
     */
    List<BeneficiaryResponse> getBeneficiariesByType(User user, BeneficiaryType type);

    /**
     * Get beneficiaries with pagination
     * @param user User entity
     * @param pageable Pagination parameters
     * @return Page of BeneficiaryResponse
     */
    Page<BeneficiaryResponse> getUserBeneficiaries(User user, Pageable pageable);

    // ========== BENEFICIARY SEARCH ==========

    /**
     * Search beneficiaries by term
     * @param user User entity
     * @param searchTerm Search term
     * @return List of matching beneficiaries
     */
    List<BeneficiaryResponse> searchBeneficiaries(User user, String searchTerm);

    /**
     * Search beneficiaries with filters
     * @param user User entity
     * @param status Status filter (optional)
     * @param type Type filter (optional)
     * @param bankName Bank name filter (optional)
     * @param searchTerm Search term (optional)
     * @param pageable Pagination parameters
     * @return Page of filtered beneficiaries
     */
    Page<BeneficiaryResponse> searchBeneficiariesWithFilters(User user, BeneficiaryStatus status,
                                                             BeneficiaryType type, String bankName,
                                                             String searchTerm, Pageable pageable);

    /**
     * Get beneficiary by nickname
     * @param user User entity
     * @param nickname Beneficiary nickname
     * @return BeneficiaryResponse or null if not found
     */
    BeneficiaryResponse getBeneficiaryByNickname(User user, String nickname);

    // ========== BENEFICIARY VALIDATION ==========

    /**
     * Check if beneficiary exists for user
     * @param user User entity
     * @param accountNumber Beneficiary account number
     * @param bankName Bank name
     * @return true if beneficiary exists
     */
    boolean beneficiaryExists(User user, String accountNumber, String bankName);

    /**
     * Check if nickname is unique for user
     * @param user User entity
     * @param nickname Nickname to check
     * @param excludeBeneficiaryId Beneficiary ID to exclude from check (for updates)
     * @return true if nickname is unique
     */
    boolean isNicknameUnique(User user, String nickname, Long excludeBeneficiaryId);

    /**
     * Validate if user can access beneficiary
     * @param beneficiaryId Beneficiary ID
     * @param user User requesting access
     * @return true if user can access
     */
    boolean canUserAccessBeneficiary(Long beneficiaryId, User user);

    // ========== BENEFICIARY USAGE TRACKING ==========

    /**
     * Mark beneficiary as used (update last used timestamp)
     * @param beneficiaryId Beneficiary ID
     * @param user User who used the beneficiary
     */
    void markBeneficiaryAsUsed(Long beneficiaryId, User user);

    /**
     * Get recently used beneficiaries
     * @param user User entity
     * @param limit Maximum number of results
     * @return List of recently used beneficiaries
     */
    List<BeneficiaryResponse> getRecentlyUsedBeneficiaries(User user, int limit);

    /**
     * Get frequently used beneficiaries
     * @param user User entity
     * @param limit Maximum number of results
     * @return List of frequently used beneficiaries
     */
    List<BeneficiaryResponse> getFrequentlyUsedBeneficiaries(User user, int limit);

    // ========== BANK INFORMATION ==========

    /**
     * Get list of external banks used by user
     * @param user User entity
     * @return List of external bank names
     */
    List<String> getExternalBanksByUser(User user);

    /**
     * Get beneficiaries by bank name
     * @param user User entity
     * @param bankName Bank name
     * @return List of beneficiaries for specified bank
     */
    List<BeneficiaryResponse> getBeneficiariesByBank(User user, String bankName);

    // ========== BULK OPERATIONS ==========

    /**
     * Get multiple beneficiaries by IDs
     * @param user User entity
     * @param beneficiaryIds List of beneficiary IDs
     * @return List of beneficiaries
     */
    List<BeneficiaryResponse> getBeneficiariesByIds(User user, List<Long> beneficiaryIds);

    /**
     * Bulk update beneficiary status
     * @param user User entity
     * @param beneficiaryIds List of beneficiary IDs
     * @param status New status
     * @return Number of updated beneficiaries
     */
    int bulkUpdateBeneficiaryStatus(User user, List<Long> beneficiaryIds, BeneficiaryStatus status);

    // ========== ACCOUNT VALIDATION ==========

    /**
     * Validate internal account number and get account details
     * @param accountNumber Account number to validate
     * @return Account details if valid, null if not found
     */
    InternalAccountDetails validateInternalAccount(String accountNumber);

    /**
     * Check if account number is internal (belongs to same bank)
     * @param accountNumber Account number to check
     * @return true if internal account exists
     */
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