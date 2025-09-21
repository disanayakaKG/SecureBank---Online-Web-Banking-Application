package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.ChangePasswordRequest;
import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * ITPersonnelController - Full system administration
 * Only IT Personnel can access these endpoints
 */
@RestController
@RequestMapping("/api/it")
public class ITPersonnelController {
    
    @Autowired
    private UserService userService;
    
    // ========== USER MANAGEMENT (Full Access) ==========
    
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserRegistrationRequest request) {
        // IT Personnel can create any role
        UserResponse user = userService.registerCustomer(request);
        return ResponseEntity.ok(ApiResponse.success("User created successfully", user));
    }
    
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(Pageable pageable) {
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success("All users retrieved", users));
    }
    
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User found", user));
    }
    
    @PutMapping("/users/{id}/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserProfile(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateProfileRequest request) {
        UserResponse user = userService.updateProfile(id, request);
        return ResponseEntity.ok(ApiResponse.success("User profile updated", user));
    }
    
    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long id,
            @RequestParam UserRole role,
            @RequestParam Long updatedBy) {
        User updater = userService.getUserEntityById(updatedBy);
        UserResponse user = userService.updateUserRole(id, role, updater);
        return ResponseEntity.ok(ApiResponse.success("User role updated", user));
    }
    
    @PutMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam UserStatus status,
            @RequestParam Long updatedBy) {
        User updater = userService.getUserEntityById(updatedBy);
        UserResponse user = userService.updateUserStatus(id, status, updater);
        return ResponseEntity.ok(ApiResponse.success("User status updated", user));
    }
    
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteUser(
            @PathVariable Long id,
            @RequestParam Long deletedBy) {
        User deleter = userService.getUserEntityById(deletedBy);
        boolean success = userService.softDeleteUser(id, deleter);
        return ResponseEntity.ok(ApiResponse.success("User deleted", success));
    }
    
    @PutMapping("/users/{id}/restore")
    public ResponseEntity<ApiResponse<UserResponse>> restoreUser(
            @PathVariable Long id,
            @RequestParam Long restoredBy) {
        User restorer = userService.getUserEntityById(restoredBy);
        UserResponse user = userService.restoreUser(id, restorer);
        return ResponseEntity.ok(ApiResponse.success("User restored", user));
    }
    
    // ========== STAFF MANAGEMENT ==========
    
    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<UserResponse>> createStaffUser(
            @Valid @RequestBody UserRegistrationRequest request,
            @RequestParam Long createdBy) {
        User creator = userService.getUserEntityById(createdBy);
        UserResponse user = userService.createStaffUser(request, creator);
        return ResponseEntity.ok(ApiResponse.success("Staff user created", user));
    }
    
    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllStaff() {
        List<UserResponse> staff = userService.getAllStaffUsers();
        return ResponseEntity.ok(ApiResponse.success("Staff retrieved", staff));
    }
    
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllCustomers() {
        List<UserResponse> customers = userService.getAllActiveCustomers();
        return ResponseEntity.ok(ApiResponse.success("Customers retrieved", customers));
    }
    
    // ========== SEARCH & VALIDATION ==========
    
    @GetMapping("/users/search")
    public ResponseEntity<ApiResponse<List<UserResponse>>> searchUsers(
            @RequestParam String term,
            @RequestParam(required = false) UserRole role) {
        List<UserResponse> users = userService.searchUsers(term, role);
        return ResponseEntity.ok(ApiResponse.success("Search results", users));
    }
    
    @GetMapping("/users/deleted")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getDeletedUsers() {
        List<UserResponse> deletedUsers = userService.getSoftDeletedUsers();
        return ResponseEntity.ok(ApiResponse.success("Deleted users retrieved", deletedUsers));
    }
    
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailExists(@RequestParam String email) {
        boolean exists = userService.isEmailRegistered(email);
        return ResponseEntity.ok(ApiResponse.success("Email check result", exists));
    }
    
    @GetMapping("/check-nic")
    public ResponseEntity<ApiResponse<Boolean>> checkNicExists(@RequestParam String nic) {
        boolean exists = userService.isNicPassportRegistered(nic);
        return ResponseEntity.ok(ApiResponse.success("NIC check result", exists));
    }
    
    // ========== SYSTEM STATISTICS ==========
    
    @GetMapping("/stats/overview")
    public ResponseEntity<ApiResponse<Object>> getSystemOverview() {
        Object stats = new Object() {
            public final long totalCustomers = userService.getTotalCustomers();
            public final long totalStaff = userService.getTotalStaff();
            public final long activeUsers = userService.countUsersByStatus(UserStatus.ACTIVE);
            public final long pendingUsers = userService.countUsersByStatus(UserStatus.PENDING);
        };
        return ResponseEntity.ok(ApiResponse.success("System overview", stats));
    }
    
    @GetMapping("/stats/by-role")
    public ResponseEntity<ApiResponse<Object>> getUserStatsByRole() {
        Object stats = new Object() {
            public final long customers = userService.countUsersByRole(UserRole.CUSTOMER);
            public final long cashiers = userService.countUsersByRole(UserRole.CASHIER);
            public final long loanManagers = userService.countUsersByRole(UserRole.LOAN_MANAGER);
            public final long bankManagers = userService.countUsersByRole(UserRole.BANK_MANAGER);
            public final long customerSupport = userService.countUsersByRole(UserRole.CUSTOMER_SUPPORT);
            public final long itPersonnel = userService.countUsersByRole(UserRole.IT_PERSONNEL);
        };
        return ResponseEntity.ok(ApiResponse.success("Role statistics", stats));
    }
}