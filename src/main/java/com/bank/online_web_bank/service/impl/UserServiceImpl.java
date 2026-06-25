package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.ChangePasswordRequest;
import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.exception.custom.UserNotFoundException;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.mapper.UserMapper;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.StaffNotificationService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.AccountType;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.repository.AccountRepository;
import java.math.BigDecimal;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private StaffNotificationService staffNotificationService;
    
    // ========== USER REGISTRATION & CREATION ==========
    
    // Register new customer user with validation and password encoding
    @Override
    public UserResponse registerCustomer(UserRegistrationRequest request) {
        // Validate registration data
        if (!UserMapper.isValidUserRegistration(request)) {
            throw new ValidationException("Invalid registration data");
        }
        
        // Check email uniqueness
        if (isEmailRegistered(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        
        // Check NIC/Passport uniqueness
        if (isNicPassportRegistered(request.getNicPassport())) {
            throw new ValidationException("NIC/Passport already registered");
        }
        
        // Create customer user with encoded password
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = UserMapper.createUserWithPassword(request, encodedPassword);
        user.setRole(UserRole.CUSTOMER);
        
        // Save and return user response
        User savedUser = userRepository.save(user);
        return UserMapper.toResponse(savedUser);
    }
    
    // Create new staff user with permission validation
    @Override
    public UserResponse createStaffUser(UserRegistrationRequest request, User createdBy) {
        // Check creator permissions
        if (!createdBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to create staff");
        }
        
        // Validate staff registration data
        if (!UserMapper.isValidStaffRegistration(request, createdBy)) {
            throw new ValidationException("Invalid staff registration data");
        }
        
        // Verify email uniqueness
        if (isEmailRegistered(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        
        // Verify NIC/Passport uniqueness
        if (isNicPassportRegistered(request.getNicPassport())) {
            throw new ValidationException("NIC/Passport already registered");
        }
        
        // Store the plain password before encoding (for email notification)
        String plainPassword = request.getPassword();
        
        // Create and save staff user
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = UserMapper.createUserWithPassword(request, encodedPassword);
        User savedUser = userRepository.save(user);
        
        // Send welcome email to the new staff member
        try {
            staffNotificationService.sendStaffWelcomeEmail(
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getRole(),
                plainPassword
            );
        } catch (Exception e) {
            // Log but don't fail the user creation if email fails
            System.err.println("Failed to send welcome email to " + savedUser.getEmail() + ": " + e.getMessage());
        }
        
        return UserMapper.toResponse(savedUser);
    }
    
    // ========== USER RETRIEVAL ==========
    
    // Get user by ID and return as response DTO
    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        return UserMapper.toResponse(user);
    }
    
    // Get user entity by ID for internal service use
    @Override
    @Transactional(readOnly = true)
    public User getUserEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
    }
    
    // Find user by email address
    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
    
    // Get all active customer users
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllActiveCustomers() {
        List<User> customers = userRepository.findActiveUsersByRole(UserRole.CUSTOMER);
        return customers.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // Get all staff users excluding customers
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllStaffUsers() {
        List<User> staff = userRepository.findAllStaffUsers(UserRole.CUSTOMER);
        return staff.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> searchUsers(String searchTerm, UserRole role) {
        List<User> users;
        
        if (role == UserRole.CUSTOMER) {
            users = userRepository.findCustomersBySearchTerm(searchTerm, role);
        } else {
            users = userRepository.findStaffBySearchTerm(searchTerm, UserRole.CUSTOMER);
        }
        
        return users.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(UserMapper::toResponse);
    }
    
    // ========== USER PROFILE MANAGEMENT ==========
    
    @Override
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getUserEntityById(userId);
        
        // Validate update request
        if (!UserMapper.isValidProfileUpdate(request, user)) {
            throw new ValidationException("Invalid profile update data");
        }
        
        // Update user entity
        UserMapper.updateEntity(user, request);
        
        // Save updated user
        User updatedUser = userRepository.save(user);
        
        return UserMapper.toResponse(updatedUser);
    }
    
    @Override
    public boolean changePassword(Long userId, ChangePasswordRequest request) {
        User user = getUserEntityById(userId);
        
        // Validate current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }
        
        // Validate passwords match
        if (!request.passwordsMatch()) {
            throw new ValidationException("New passwords do not match");
        }
        
        // Validate password strength
        if (!request.isPasswordStrong()) {
            throw new ValidationException("Password does not meet security requirements");
        }
        
        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        return true;
    }
    
    @Override
    public UserResponse updateUserStatus(Long userId, UserStatus status, User updatedBy) {
        User user = getUserEntityById(userId);
        
        // Validate updater has permission
        if (!updatedBy.canManageStaff() && !updatedBy.getUserId().equals(userId)) {
            throw new ValidationException("Insufficient permissions to update user status");
        }
        
        // Update status
        user.setStatus(status);
        User updatedUser = userRepository.save(user);
        
        return UserMapper.toResponse(updatedUser);
    }
    
    @Override
    public UserResponse updateUserRole(Long userId, UserRole role, User updatedBy) {
        User user = getUserEntityById(userId);
        
        // Validate updater has permission
        if (!updatedBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to update user role");
        }
        
        // Update role
        user.setRole(role);
        User updatedUser = userRepository.save(user);
        
        return UserMapper.toResponse(updatedUser);
    }
    
    // ========== STAFF MANAGEMENT ==========
    
    @Override
    @Transactional
    public UserResponse updateStaffDetails(Long userId, UserRegistrationRequest request, User updatedBy) {
        User user = getUserEntityById(userId);
        
        // Validate updater has permission
        if (!updatedBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to update staff details");
        }
        
        // Validate it's a staff member
        if (user.getRole() == UserRole.CUSTOMER) {
            throw new ValidationException("Cannot update customer via staff management");
        }
        
        // Update staff details
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (isEmailRegistered(request.getEmail())) {
                throw new ValidationException("Email already registered");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getNicPassport() != null && !request.getNicPassport().equals(user.getNicPassport())) {
            if (isNicPassportRegistered(request.getNicPassport())) {
                throw new ValidationException("NIC/Passport already registered");
            }
            user.setNicPassport(request.getNicPassport());
        }
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getRole() != null && request.getRole() != UserRole.CUSTOMER) {
            user.setRole(request.getRole());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        if (request.getTwoFactorEnabled() != null) {
            user.setTwoFactorEnabled(request.getTwoFactorEnabled());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        
        return UserMapper.toResponse(updatedUser);
    }
    
    @Override
    @Transactional
    public boolean updateStaffPassword(Long userId, String newPassword, User updatedBy) {
        User user = getUserEntityById(userId);
        
        // Validate updater has permission
        if (!updatedBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to update password");
        }
        
        // Update password (works for both customers and staff)
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean hardDeleteUser(Long userId, User deletedBy) {
        User user = getUserEntityById(userId);
        
        // Validate deleter has permission
        if (!deletedBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to delete user");
        }
        
        // Prevent deleting customers - they should only be soft deleted
        if (user.getRole() == UserRole.CUSTOMER) {
            throw new ValidationException("Customers cannot be permanently deleted. Use soft delete instead.");
        }
        
        // Prevent deleting own account
        if (user.getUserId().equals(deletedBy.getUserId())) {
            throw new ValidationException("Cannot delete your own account");
        }
        
        // Hard delete from database - this permanently removes the staff record
        userRepository.delete(user);
        return true;
    }
    
    // ========== USER VALIDATION ==========
    
    @Override
    @Transactional(readOnly = true)
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isNicPassportRegistered(String nicPassport) {
        return userRepository.existsByNicPassport(nicPassport);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canPerformAction(User user, String action) {
        if (user == null) return false;
        
        switch (action) {
            case "MANAGE_STAFF":
                return user.canManageStaff();
            case "PROCESS_TRANSACTIONS":
                return user.canProcessTransactions();
            case "MANAGE_LOANS":
                return user.getRole() == UserRole.LOAN_MANAGER || user.getRole() == UserRole.BANK_MANAGER;
            case "SYSTEM_CONFIG":
                return user.getRole() == UserRole.IT_PERSONNEL;
            default:
                return false;
        }
    }
    
    // ========== SOFT DELETE MANAGEMENT ==========
    
    @Override
    public boolean softDeleteUser(Long userId, User deletedBy) {
        User user = getUserEntityById(userId);
        
        // Validate deleter has permission
        if (!deletedBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to delete user");
        }
        
        // Cannot delete self
        if (user.getUserId().equals(deletedBy.getUserId())) {
            throw new ValidationException("Cannot delete your own account");
        }
        
        // Perform soft delete
        user.setIsSoftDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setDeletedById(deletedBy.getUserId());
        user.setStatus(UserStatus.INACTIVE);
        
        userRepository.save(user);
        return true;
    }
    
    @Override
    public UserResponse restoreUser(Long userId, User restoredBy) {
        User user = getUserEntityById(userId);
        
        // Validate restorer has permission
        if (!restoredBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to restore user");
        }
        
        // Validate user is soft deleted
        if (!user.getIsSoftDeleted()) {
            throw new ValidationException("User is not deleted");
        }
        
        // Restore user
        user.setIsSoftDeleted(false);
        user.setDeletedAt(null);
        user.setDeletedById(null);
        user.setStatus(UserStatus.ACTIVE);
        
        User restoredUser = userRepository.save(user);
        return UserMapper.toResponse(restoredUser);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getSoftDeletedUsers() {
        List<User> deletedUsers = userRepository.findSoftDeletedUsers();
        return deletedUsers.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== USER STATISTICS ==========
    
    @Override
    @Transactional(readOnly = true)
    public long countUsersByRole(UserRole role) {
        return userRepository.countByRole(role);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countUsersByStatus(UserStatus status) {
        return userRepository.countByStatus(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getTotalCustomers() {
        return userRepository.countByRole(UserRole.CUSTOMER);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getTotalStaff() {
        return userRepository.findAllStaffUsers(UserRole.CUSTOMER).size();
    }
    // Initialize system admin user on application startup
    @PostConstruct
    public void initializeDefaultAdmin() {
        try {
            // Check if admin user already exists
            Optional<User> existingAdmin = userRepository.findByEmail("admin@bank.lk");
            
            if (existingAdmin.isPresent()) {
                // Update existing admin with latest settings
                User admin = existingAdmin.get();
                admin.setPassword(passwordEncoder.encode("TestPassword123!"));
                admin.setFirstName("System");
                admin.setLastName("Administrator");
                admin.setRole(UserRole.IT_PERSONNEL);
                admin.setStatus(UserStatus.ACTIVE);
                userRepository.save(admin);
                
                System.out.println("✅ Existing IT Personnel updated:");
                System.out.println("   Email: admin@bank.lk");
                System.out.println("   Password: TestPassword123!");
                System.out.println("   Role: IT_PERSONNEL");
            } else {
                // Check if any IT Personnel exists in system
                long itCount = userRepository.countByRole(UserRole.IT_PERSONNEL);
                
                if (itCount == 0) {
                    // Create system admin user
                    User defaultAdmin = User.builder()
                        .firstName("System")
                        .lastName("Administrator")
                        .email("admin@bank.lk")
                        .password(passwordEncoder.encode("TestPassword123!"))
                        .nicPassport("DEFAULT001")
                        .role(UserRole.IT_PERSONNEL)
                        .status(UserStatus.ACTIVE)
                        .twoFactorEnabled(false)
                        .isSoftDeleted(false)
                        .build();
                    
                    userRepository.save(defaultAdmin);
                    
                    System.out.println("✅ Default IT Personnel created:");
                    System.out.println("   Email: admin@bank.lk");
                    System.out.println("   Password: TestPassword123!");
                    System.out.println("   Role: IT_PERSONNEL");
                }
            }
            
            // Find all customers and create a default savings account if they don't have one
            try {
                List<User> customers = userRepository.findByRole(UserRole.CUSTOMER);
                for (User customer : customers) {
                    List<Account> existingAccounts = accountRepository.findByUser(customer);
                    if (existingAccounts.isEmpty()) {
                        String prefix = "SAV";
                        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
                        String rand = String.format("%04d", new java.util.Random().nextInt(10000));
                        String accountNumber = prefix + timestamp + rand;
                        
                        Account account = Account.builder()
                                .accountNumber(accountNumber)
                                .accountType(AccountType.SAVINGS)
                                .user(customer)
                                .balance(new BigDecimal("50000.00"))
                                .availableBalance(new BigDecimal("50000.00"))
                                .status(AccountStatus.ACTIVE)
                                .build();
                        
                        accountRepository.save(account);
                        System.out.println("==================================================");
                        System.out.println(">>> AUTO-SEEDED: Savings Account created for customer " + customer.getEmail() + ": " + accountNumber + " <<<");
                        System.out.println("==================================================");
                    }
                }
            } catch (Exception ex) {
                System.err.println("❌ Error auto-seeding customer account: " + ex.getMessage());
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error creating admin user: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findByRoleAndStatus(UserRole role, UserStatus status) {
        List<User> users = userRepository.findByRoleAndStatus(role, status);
        return users.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findUserByRole(UserRole role) {
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findUserByStatus(UserStatus status) {
        List<User> users = userRepository.findByStatus(status);
        return users.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
}