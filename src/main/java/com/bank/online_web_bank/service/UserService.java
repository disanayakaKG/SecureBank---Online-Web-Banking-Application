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

    UserResponse updateStaffDetails(Long userId, UserRegistrationRequest request, User updatedBy);
    
    boolean updateStaffPassword(Long userId, String newPassword, User updatedBy);

    boolean hardDeleteUser(Long userId, User deletedBy);
    
    // ========== USER VALIDATION ==========
    
    boolean isEmailRegistered(String email);
    
    boolean isNicPassportRegistered(String nicPassport);
    
    boolean canPerformAction(User user, String action);
    
    // ========== SOFT DELETE MANAGEMENT ==========

    boolean softDeleteUser(Long userId, User deletedBy);

    UserResponse restoreUser(Long userId, User restoredBy);

    List<UserResponse> getSoftDeletedUsers();
    
    // ========== USER STATISTICS ==========

    long countUsersByRole(UserRole role);

    long countUsersByStatus(UserStatus status);

    long getTotalCustomers();

    long getTotalStaff();

    List<UserResponse> findByRoleAndStatus(UserRole role, UserStatus status);

    List<UserResponse> findUserByRole(UserRole role);

    List<UserResponse> findUserByStatus(UserStatus status);
}