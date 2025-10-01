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

@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // ========== USER REGISTRATION & CREATION ==========
    
    @Override
    public UserResponse registerCustomer(UserRegistrationRequest request) {
        // Validate request
        if (!UserMapper.isValidUserRegistration(request)) {
            throw new ValidationException("Invalid registration data");
        }
        
        // Check if email already exists
        if (isEmailRegistered(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        
        // Check if NIC/Passport already exists
        if (isNicPassportRegistered(request.getNicPassport())) {
            throw new ValidationException("NIC/Passport already registered");
        }
        
        // Create user entity with encoded password
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = UserMapper.createUserWithPassword(request, encodedPassword);
        user.setRole(UserRole.CUSTOMER); // Force customer role
        
        // Save user
        User savedUser = userRepository.save(user);
        
        return UserMapper.toResponse(savedUser);
    }
    
    @Override
    public UserResponse createStaffUser(UserRegistrationRequest request, User createdBy) {
        // Validate creator has permission
        if (!createdBy.canManageStaff()) {
            throw new ValidationException("Insufficient permissions to create staff");
        }
        
        // Validate staff registration
        if (!UserMapper.isValidStaffRegistration(request, createdBy)) {
            throw new ValidationException("Invalid staff registration data");
        }
        
        // Check email and NIC uniqueness
        if (isEmailRegistered(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        
        if (isNicPassportRegistered(request.getNicPassport())) {
            throw new ValidationException("NIC/Passport already registered");
        }
        
        // Create staff user
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = UserMapper.createUserWithPassword(request, encodedPassword);
        
        // Save user
        User savedUser = userRepository.save(user);
        
        return UserMapper.toResponse(savedUser);
    }
    
    // ========== USER RETRIEVAL ==========
    
    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        return UserMapper.toResponse(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public User getUserEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllActiveCustomers() {
        List<User> customers = userRepository.findActiveUsersByRole(UserRole.CUSTOMER);
        return customers.stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
    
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
            throw new ValidationException("Insufficient permissions to update staff password");
        }
        
        // Validate it's a staff member
        if (user.getRole() == UserRole.CUSTOMER) {
            throw new ValidationException("Cannot update customer password via staff management");
        }
        
        // Update password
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
        
        // Validate it's a staff member
        if (user.getRole() == UserRole.CUSTOMER) {
            throw new ValidationException("Cannot delete customers via staff management");
        }
        
        // Prevent deleting own account
        if (user.getUserId().equals(deletedBy.getUserId())) {
            throw new ValidationException("Cannot delete your own account");
        }
        
        // Hard delete from database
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
    /**
     * Initialize default users for testing
     * Runs automatically when application starts
     */
    @PostConstruct
    public void initializeDefaultAdmin() {
        try {
            // Check for existing admin@bank.lk user first
            Optional<User> existingAdmin = userRepository.findByEmail("admin@bank.lk");
            
            if (existingAdmin.isPresent()) {
                // Update existing admin with correct password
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
                // Check if any other IT Personnel exists
                long itCount = userRepository.countByRole(UserRole.IT_PERSONNEL);
                
                if (itCount == 0) {
                    // Create default IT admin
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

            // Create Cashier user if doesn't exist
            if (!userRepository.findByEmail("cashier@bank.lk").isPresent()) {
                User cashier = User.builder()
                    .firstName("John")
                    .lastName("Cashier")
                    .email("cashier@bank.lk")
                    .password(passwordEncoder.encode("TestPassword123!"))
                    .nicPassport("CASH001")
                    .phoneNumber("+94712345678")
                    .address("Bank Building, Colombo")
                    .role(UserRole.CASHIER)
                    .status(UserStatus.ACTIVE)
                    .twoFactorEnabled(false)
                    .isSoftDeleted(false)
                    .build();
                
                userRepository.save(cashier);
                
                System.out.println("✅ Cashier user created:");
                System.out.println("   Email: cashier@bank.lk");
                System.out.println("   Password: TestPassword123!");
                System.out.println("   Role: CASHIER");
            }

            // Create Loan Manager user if doesn't exist
            if (!userRepository.findByEmail("loanmanager@bank.lk").isPresent()) {
                User loanManager = User.builder()
                    .firstName("Sarah")
                    .lastName("Manager")
                    .email("loanmanager@bank.lk")
                    .password(passwordEncoder.encode("TestPassword123!"))
                    .nicPassport("LOAN001")
                    .phoneNumber("+94712345679")
                    .address("Bank Building, Colombo")
                    .role(UserRole.LOAN_MANAGER)
                    .status(UserStatus.ACTIVE)
                    .twoFactorEnabled(false)
                    .isSoftDeleted(false)
                    .build();
                
                userRepository.save(loanManager);
                
                System.out.println("✅ Loan Manager user created:");
                System.out.println("   Email: loanmanager@bank.lk");
                System.out.println("   Password: TestPassword123!");
                System.out.println("   Role: LOAN_MANAGER");
            }

            // Create sample customers if they don't exist
            createSampleCustomerIfNotExists("alice@customer.com", "Alice", "Johnson", "CUST001", "+94771234567");
            createSampleCustomerIfNotExists("bob@customer.com", "Bob", "Smith", "CUST002", "+94771234568");
            createSampleCustomerIfNotExists("charlie@customer.com", "Charlie", "Brown", "CUST003", "+94771234569");
            
        } catch (Exception e) {
            System.err.println("❌ Error creating default users: " + e.getMessage());
        }
    }

    private void createSampleCustomerIfNotExists(String email, String firstName, String lastName, String nic, String phone) {
        if (!userRepository.findByEmail(email).isPresent()) {
            User customer = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode("TestPassword123!"))
                .nicPassport(nic)
                .phoneNumber(phone)
                .address("Sample Address, Colombo")
                .role(UserRole.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .twoFactorEnabled(false)
                .isSoftDeleted(false)
                .build();
            
            userRepository.save(customer);
            System.out.println("✅ Sample customer created: " + email);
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