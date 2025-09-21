package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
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
    public static LoginResponse toLoginResponse(User user, String sessionId, String token) {
        if (user == null) {
            return null;
        }
        
        return LoginResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .sessionId(sessionId)
                .loginTime(LocalDateTime.now())
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .requiresPasswordChange(false) // Set based on business logic
                .build();
    }
    
    // User entity → LoginResponse (session-based)
    public static LoginResponse toLoginResponse(User user, String sessionId) {
        if (user == null) {
            return null;
        }
        
        LocalDateTime loginTime = LocalDateTime.now();
        LocalDateTime sessionExpiry = loginTime.plusMinutes(30); // Default 30 minutes
        
        return LoginResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .sessionId(sessionId)
                .loginTime(loginTime)
                .sessionExpiresAt(sessionExpiry)
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .requiresPasswordChange(false) // Set based on business logic
                .sessionTimeoutMinutes(30)
                .rememberMe(false)
                .build();
    }
    
    // Overloaded method with remember me and custom timeout
    public static LoginResponse toLoginResponse(User user, String sessionId, boolean rememberMe, int timeoutMinutes) {
        if (user == null) {
            return null;
        }
        
        LocalDateTime loginTime = LocalDateTime.now();
        int actualTimeout = rememberMe ? (7 * 24 * 60) : timeoutMinutes; // 7 days if remember me
        LocalDateTime sessionExpiry = loginTime.plusMinutes(actualTimeout);
        
        return LoginResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .sessionId(sessionId)
                .loginTime(loginTime)
                .sessionExpiresAt(sessionExpiry)
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .requiresPasswordChange(false)
                .sessionTimeoutMinutes(actualTimeout)
                .rememberMe(rememberMe)
                .build();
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
    public static boolean isValidUserRegistration(UserRegistrationRequest request) {
    if (request == null) {
        return false;
    }
    
    // Basic validation
    if (!hasValidNameFormat(request)) {
        return false;
    }
    
    // Sri Lankan specific validation
    return isValidForSriLankanBanking(request);
    }

    // Helper method for name validation
    private static boolean hasValidNameFormat(UserRegistrationRequest request) {
        return request.getFirstName() != null && 
            request.getLastName() != null &&
            request.getFirstName().trim().length() > 0 &&
            request.getLastName().trim().length() > 0;
    }

    // Helper method for Sri Lankan banking validation
    private static boolean isValidForSriLankanBanking(UserRegistrationRequest request) {
        // Add your Sri Lankan specific validation logic
        return request.getNicPassport() != null && 
            request.getNicPassport().matches("^[0-9]{9}[vVxX]$|^[0-9]{12}$"); // NIC format
    }
}
