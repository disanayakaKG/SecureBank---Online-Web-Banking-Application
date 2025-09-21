package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.respone.LoginResponsed;
import com.bank.online_web_bank.dto.respone.UserResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;

import java.time.LocalDateTime;

public class UserMapper {
    
    // UserRegistrationRequest → User entity
    public static User toEntity(UserRegistrationRequest request) {
        if (request == null) {
            return null;
        }
        
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail().toLowerCase())
                .nicPassport(request.getNicPassport().toUpperCase())
                .phoneNumber(request.getNormalizedPhoneNumber())
                .address(request.getAddress())
                .role(request.getRole() != null ? request.getRole() : UserRole.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .twoFactorEnabled(request.getTwoFactorEnabled() != null ? request.getTwoFactorEnabled() : false)
                .isSoftDeleted(false)
                .deletedAt(null)
                .deletedById(null)
                .build();
    }
    
    // UpdateProfileRequest → User entity (partial update)
    public static void updateEntity(User existingUser, UpdateProfileRequest request) {
        if (existingUser == null || request == null) {
            return;
        }
        
        // Update basic information
        if (request.getFirstName() != null) {
            existingUser.setFirstName(request.getFirstName());
        }
        
        if (request.getLastName() != null) {
            existingUser.setLastName(request.getLastName());
        }
        
        // Update contact information
        if (request.hasPhoneNumber()) {
            existingUser.setPhoneNumber(request.getNormalizedPhoneNumber());
        }
        
        if (request.hasAddress()) {
            existingUser.setAddress(request.getAddress());
        }
        
        // Update security preferences
        if (request.getTwoFactorEnabled() != null) {
            existingUser.setTwoFactorEnabled(request.getTwoFactorEnabled());
        }
    }
    
    // User entity → UserResponse
    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return UserResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .nicPassport(user.getNicPassport())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .role(user.getRole())
                .roleDisplayName(user.getRoleDisplayName())
                .status(user.getStatus())
                .statusDisplayName(user.getStatusDisplayName())
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .isActive(user.isActive())
                .isStaff(user.isStaff())
                .isCustomer(user.isCustomer())
                .build();
    }
    
    // User entity → LoginResponse (user info part)
    public static LoginResponsed toLoginResponse(User user, String sessionId, String token) {
        if (user == null) {
            return null;
        }
        
        return LoginResponsed.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .sessionId(sessionId)
                .token(token)
                .loginTime(LocalDateTime.now())
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .requiresPasswordChange(false) // Set based on business logic
                .build();
    }
    
    // Overloaded method without token
    public static LoginResponsed toLoginResponse(User user, String sessionId) {
        return toLoginResponse(user, sessionId, null);
    }
    
    // Helper method for staff registration validation
    public static boolean isValidStaffRegistration(UserRegistrationRequest request, User currentUser) {
        if (request == null || currentUser == null) {
            return false;
        }
        
        // Only managers can create staff accounts
        if (!currentUser.canManageStaff()) {
            return false;
        }
        
        // Check if role is specified for staff registration
        return request.getRole() != null && request.getRole() != UserRole.CUSTOMER;
    }
    
    // Helper method for profile update validation
    public static boolean isValidProfileUpdate(UpdateProfileRequest request, User currentUser) {
        if (request == null || currentUser == null) {
            return false;
        }
        
        // Basic validation
        if (!request.hasValidNameFormat()) {
            return false;
        }
        
        // Sri Lankan specific validation
        return request.isValidForSriLankanBanking();
    }
    
    // Helper method to check if user can be updated by current user
    public static boolean canUpdateUser(User targetUser, User currentUser) {
        if (targetUser == null || currentUser == null) {
            return false;
        }
        
        // Users can update themselves
        if (targetUser.getUserId().equals(currentUser.getUserId())) {
            return true;
        }
        
        // Staff with management privileges can update other users
        return currentUser.canManageStaff();
    }
    
    // Create user with encoded password
    public static User createUserWithPassword(UserRegistrationRequest request, String encodedPassword) {
        User user = toEntity(request);
        if (user != null) {
            user.setPassword(encodedPassword);
        }
        return user;
    }
    
    // Helper method for search/listing
    public static UserResponse toSearchResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return UserResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .roleDisplayName(user.getRoleDisplayName())
                .status(user.getStatus())
                .statusDisplayName(user.getStatusDisplayName())
                .isActive(user.isActive())
                .isStaff(user.isStaff())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
