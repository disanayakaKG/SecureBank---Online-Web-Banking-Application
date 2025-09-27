package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Staff Management API Controller
 * Handles staff CRUD operations for IT administrators
 * Database-driven implementation - no hardcoded demo data
 */
@Slf4j
@RestController
@RequestMapping("/api/staff")
@CrossOrigin(origins = "*")
public class StaffApiController {
    
    @Autowired
    private UserService userService;
    
    // ========== HELPER METHODS ==========
    
    /**
     * Get current IT administrator from session and validate permissions
     */
    private User getCurrentAdminUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("No active session found. Please login first.");
        }
        
        User user = userService.getUserEntityById(userId);
        if (user.getRole() != UserRole.IT_PERSONNEL) {
            throw new RuntimeException("Access denied. IT Personnel role required.");
        }
        
        return user;
    }
    
    // ========== STAFF CRUD OPERATIONS ==========
    
    /**
     * Create new staff member
     * POST /api/staff
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createStaff(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get current admin user
            User adminUser = getCurrentAdminUser(session);
            
            // Validate that it's a staff role (not customer)
            if (request.getRole() == null || request.getRole() == UserRole.CUSTOMER) {
                response.put("success", false);
                response.put("message", "Invalid role for staff creation");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Create staff user
            UserResponse newStaff = userService.createStaffUser(request, adminUser);
            
            log.info("Staff created by IT admin {}: {} ({})", adminUser.getEmail(), newStaff.getEmail(), newStaff.getRole());
            
            response.put("success", true);
            response.put("message", "Staff member created successfully");
            response.put("data", newStaff);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            log.error("Staff creation failed: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Failed to create staff: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get staff by ID
     * GET /api/staff/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getStaffById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserResponse staff = userService.getUserById(id);
            
            // Ensure it's a staff member (not customer)
            if (staff.getRole() == UserRole.CUSTOMER) {
                response.put("success", false);
                response.put("message", "User is not a staff member");
                return ResponseEntity.badRequest().body(response);
            }
            
            response.put("success", true);
            response.put("data", staff);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve staff: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Update staff member (full update)
     * PUT /api/staff/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateStaff(
            @PathVariable Long id,
            @Valid @RequestBody UserRegistrationRequest request,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User adminUser = getCurrentAdminUser(session);
            
            // Validate that it's a staff role (not customer)
            if (request.getRole() != null && request.getRole() == UserRole.CUSTOMER) {
                response.put("success", false);
                response.put("message", "Invalid role for staff update");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Update staff details
            UserResponse updatedStaff = userService.updateStaffDetails(id, request, adminUser);
            
            // Update password if provided
            if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
                userService.updateStaffPassword(id, request.getPassword(), adminUser);
            }
            
            log.info("Staff updated by IT admin {}: {} ({})", adminUser.getEmail(), updatedStaff.getEmail(), updatedStaff.getRole());
            
            response.put("success", true);
            response.put("message", "Staff member updated successfully");
            response.put("data", updatedStaff);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Staff update failed: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Failed to update staff: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Update staff status
     * PUT /api/staff/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStaffStatus(
            @PathVariable Long id,
            @RequestParam UserStatus status,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User adminUser = getCurrentAdminUser(session);
            UserResponse updatedStaff = userService.updateUserStatus(id, status, adminUser);
            
            log.info("Staff status updated by IT admin {}: {} -> {}", adminUser.getEmail(), updatedStaff.getEmail(), status);
            
            response.put("success", true);
            response.put("message", "Staff status updated successfully");
            response.put("data", updatedStaff);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Staff status update failed: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Failed to update staff status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Update staff role
     * PUT /api/staff/{id}/role
     */
    @PutMapping("/{id}/role")
    public ResponseEntity<Map<String, Object>> updateStaffRole(
            @PathVariable Long id,
            @RequestParam UserRole role,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate role is a staff role
            if (role == UserRole.CUSTOMER) {
                response.put("success", false);
                response.put("message", "Cannot assign customer role to staff");
                return ResponseEntity.badRequest().body(response);
            }
            
            User adminUser = getCurrentAdminUser(session);
            UserResponse updatedStaff = userService.updateUserRole(id, role, adminUser);
            
            log.info("Staff role updated by IT admin {}: {} -> {}", adminUser.getEmail(), updatedStaff.getEmail(), role);
            
            response.put("success", true);
            response.put("message", "Staff role updated successfully");
            response.put("data", updatedStaff);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Staff role update failed: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Failed to update staff role: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Soft delete staff member
     * DELETE /api/staff/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteStaff(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User adminUser = getCurrentAdminUser(session);
            boolean deleted = userService.hardDeleteUser(id, adminUser);
            
            if (deleted) {
                log.info("Staff hard deleted by IT admin {}: user ID {}", adminUser.getEmail(), id);
                response.put("success", true);
                response.put("message", "Staff member deleted permanently");
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete staff member");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Staff deletion failed: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Failed to delete staff: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Soft delete staff member (alternative endpoint)
     * DELETE /api/staff/{id}/soft
     */
    @DeleteMapping("/{id}/soft")
    public ResponseEntity<Map<String, Object>> softDeleteStaff(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User adminUser = getCurrentAdminUser(session);
            boolean deleted = userService.softDeleteUser(id, adminUser);
            
            if (deleted) {
                log.info("Staff soft deleted by IT admin {}: user ID {}", adminUser.getEmail(), id);
                response.put("success", true);
                response.put("message", "Staff member deactivated successfully");
            } else {
                response.put("success", false);
                response.put("message", "Failed to deactivate staff member");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Staff soft deletion failed: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Failed to deactivate staff: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get all staff members from database
     * GET /api/staff
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllStaff() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<UserResponse> staffUsers = userService.getAllStaffUsers();
            
            response.put("success", true);
            response.put("data", staffUsers);
            response.put("total", staffUsers.size());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve staff: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Get staff by role from database
     * GET /api/staff/role/{role}
     */
    @GetMapping("/role/{role}")
    public ResponseEntity<Map<String, Object>> getStaffByRole(@PathVariable String role) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserRole userRole = UserRole.valueOf(role.toUpperCase());
            List<UserResponse> staffUsers = userService.findUserByRole(userRole);
            
            response.put("success", true);
            response.put("data", staffUsers);
            response.put("total", staffUsers.size());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "Invalid role: " + role);
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve staff by role: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Get staff by role and status from database
     * GET /api/staff/role/{role}/status/{status}
     */
    @GetMapping("/role/{role}/status/{status}")
    public ResponseEntity<Map<String, Object>> getStaffByRoleAndStatus(
            @PathVariable String role, 
            @PathVariable String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserRole userRole = UserRole.valueOf(role.toUpperCase());
            UserStatus userStatus = UserStatus.valueOf(status.toUpperCase());
            List<UserResponse> staffUsers = userService.findByRoleAndStatus(userRole, userStatus);
            
            response.put("success", true);
            response.put("data", staffUsers);
            response.put("total", staffUsers.size());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "Invalid role or status: " + role + "/" + status);
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve staff: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Get available staff roles
     * GET /api/staff/roles
     */
    @GetMapping("/roles")
    public ResponseEntity<Map<String, Object>> getAvailableRoles() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<String> roles = Arrays.asList(
                UserRole.IT_PERSONNEL.name(),
                UserRole.BANK_MANAGER.name(),
                UserRole.LOAN_MANAGER.name(),
                UserRole.CASHIER.name(),
                UserRole.CUSTOMER_SUPPORT.name()
            );
            
            response.put("success", true);
            response.put("data", roles);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve roles: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Get available user statuses
     * GET /api/staff/statuses
     */
    @GetMapping("/statuses")
    public ResponseEntity<Map<String, Object>> getAvailableStatuses() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<String> statuses = Arrays.asList(
                UserStatus.ACTIVE.name(),
                UserStatus.INACTIVE.name(),
                UserStatus.PENDING.name(),
                UserStatus.SUSPENDED.name()
            );
            
            response.put("success", true);
            response.put("data", statuses);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve statuses: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}