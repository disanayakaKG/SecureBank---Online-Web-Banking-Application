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

/**
 * UserService Interface - University Level Banking System
 * Manages user operations, profile management, and staff administration
 */
public interface UserService {
    
    // ========== USER REGISTRATION & CREATION ==========
    
    /**
     * Register new customer
     * @param request Customer registration details
     * @return UserResponse with created user details
     */
    UserResponse registerCustomer(UserRegistrationRequest request);
    
    /**
     * Create staff user (by managers)
     * @param request Staff registration details
     * @param createdBy Manager who is creating the staff
     * @return UserResponse with created staff details
     */
    UserResponse createStaffUser(UserRegistrationRequest request, User createdBy);
    
    // ========== USER RETRIEVAL ==========
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return UserResponse or null if not found
     */
    UserResponse getUserById(Long userId);
    
    /**
     * Get user entity by ID (for internal service use)
     * @param userId User ID
     * @return User entity
     */
    User getUserEntityById(Long userId);
    
    /**
     * Get user by email
     * @param email User email
     * @return User entity or null if not found
     */
    User getUserByEmail(String email);
    
    /**
     * Get all active customers
     * @return List of customer UserResponse
     */
    List<UserResponse> getAllActiveCustomers();
    
    /**
     * Get all staff users
     * @return List of staff UserResponse
     */
    List<UserResponse> getAllStaffUsers();
    
    /**
     * Search users by term (name, email)
     * @param searchTerm Search term
     * @param role Filter by role (optional)
     * @return List of matching UserResponse
     */
    List<UserResponse> searchUsers(String searchTerm, UserRole role);
    
    /**
     * Get users with pagination
     * @param pageable Pagination parameters
     * @return Page of UserResponse
     */
    Page<UserResponse> getAllUsers(Pageable pageable);
    
    // ========== USER PROFILE MANAGEMENT ==========
    
    /**
     * Update user profile
     * @param userId User ID
     * @param request Profile update details
     * @return Updated UserResponse
     */
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);
    
    /**
     * Change user password
     * @param userId User ID
     * @param request Password change details
     * @return true if successful
     */
    boolean changePassword(Long userId, ChangePasswordRequest request);
    
    /**
     * Update user status
     * @param userId User ID
     * @param status New status
     * @param updatedBy User who is updating
     * @return Updated UserResponse
     */
    UserResponse updateUserStatus(Long userId, UserStatus status, User updatedBy);
    
    /**
     * Update user role (by managers)
     * @param userId User ID
     * @param role New role
     * @param updatedBy Manager who is updating
     * @return Updated UserResponse
     */
    UserResponse updateUserRole(Long userId, UserRole role, User updatedBy);
    
    // ========== USER VALIDATION ==========
    
    /**
     * Check if email is already registered
     * @param email Email to check
     * @return true if email exists
     */
    boolean isEmailRegistered(String email);
    
    /**
     * Check if NIC/Passport is already registered
     * @param nicPassport NIC/Passport to check
     * @return true if already exists
     */
    boolean isNicPassportRegistered(String nicPassport);
    
    /**
     * Validate user can perform action
     * @param user User entity
     * @param action Action to validate
     * @return true if allowed
     */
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
}