package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.request.ChangePasswordRequest;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    
    // ========== USER REGISTRATION & CREATION ==========
    
    UserResponse registerCustomer(UserRegistrationRequest request);
    
    UserResponse createStaffUser(UserRegistrationRequest request, User createdBy);
    
    // ========== USER RETRIEVAL ==========
    
    UserResponse getUserById(Long userId);
    
    User getUserEntityById(Long userId);
    
    User getUserByEmail(String email);
    
    List<UserResponse> getAllActiveCustomers();
    
    List<UserResponse> getAllStaffUsers();
    
    List<UserResponse> searchUsers(String searchTerm, UserRole role);
    
    Page<UserResponse> getAllUsers(Pageable pageable);
    
    // ========== USER PROFILE MANAGEMENT ==========
    
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);
    
    boolean changePassword(Long userId, ChangePasswordRequest request);
    
    UserResponse updateUserStatus(Long userId, UserStatus status, User updatedBy);
    
    UserResponse updateUserRole(Long userId, UserRole role, User updatedBy);
    
    // ========== STAFF MANAGEMENT ==========
    
    /**
     * Update full staff details
     * @param userId User ID
     * @param request Update request with staff details
     * @param updatedBy User who is updating
     * @return Updated UserResponse
     */
    UserResponse updateStaffDetails(Long userId, UserRegistrationRequest request, User updatedBy);
    
    /**
     * Update staff password
     * @param userId User ID
     * @param newPassword New password (plain text - will be encoded)
     * @param updatedBy User who is updating password
     * @return true if successful
     */
    boolean updateStaffPassword(Long userId, String newPassword, User updatedBy);
    
    /**
     * Hard delete user (permanent deletion from database)
     * @param userId User ID
     * @param deletedBy User who is deleting
     * @return true if successful
     */
    boolean hardDeleteUser(Long userId, User deletedBy);
    
    // ========== USER VALIDATION ==========
    
    boolean isEmailRegistered(String email);
    
    boolean isNicPassportRegistered(String nicPassport);
    
    boolean canPerformAction(User user, String action);
    
    // ========== SOFT DELETE MANAGEMENT ==========
    
    /**
     * Soft delete user
     * @param userId User ID
     * @param deletedBy User who is deleting
     * @return true if successful
     */
    boolean softDeleteUser(Long userId, User deletedBy);
    
    /**
     * Restore soft deleted user
     * @param userId User ID
     * @param restoredBy User who is restoring
     * @return UserResponse of restored user
     */
    UserResponse restoreUser(Long userId, User restoredBy);
    
    /**
     * Get soft deleted users
     * @return List of soft deleted UserResponse
     */
    List<UserResponse> getSoftDeletedUsers();
    
    // ========== USER STATISTICS ==========
    
    /**
     * Count users by role
     * @param role User role
     * @return Count of users with role
     */
    long countUsersByRole(UserRole role);
    
    /**
     * Count users by status
     * @param status User status
     * @return Count of users with status
     */
    long countUsersByStatus(UserStatus status);
    
    /**
     * Get total customer count
     * @return Total active customers
     */
    long getTotalCustomers();
    
    /**
     * Get total staff count
     * @return Total active staff
     */
    long getTotalStaff();

    List<UserResponse> findByRoleAndStatus(UserRole role, UserStatus status);

    List<UserResponse> findUserByRole(UserRole role);

    List<UserResponse> findUserByStatus(UserStatus status);
}