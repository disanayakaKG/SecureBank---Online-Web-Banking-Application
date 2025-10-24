package com.bank.online_web_bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
       
       // Basic user lookup methods
       Optional<User> findByEmail(String email);
       Optional<User> findByNicPassport(String nicPassport);
       
       // Existence check methods (excluding soft-deleted users)
       @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email AND u.isSoftDeleted = false")
       boolean existsByEmail(@Param("email") String email);
       
       @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.nicPassport = :nicPassport AND u.isSoftDeleted = false")
       boolean existsByNicPassport(@Param("nicPassport") String nicPassport);
       
       // Role-based queries
       List<User> findByRole(UserRole role);
       List<User> findByRoleNot(UserRole role);
       List<User> findByRoleIn(List<UserRole> roles);
       
       // Status-based queries
       List<User> findByStatus(UserStatus status);
       List<User> findByStatusAndRoleNot(UserStatus status, UserRole excludeRole);
       
       // Staff management queries
       @Query("SELECT u FROM User u WHERE u.role != :excludeRole")
       List<User> findAllStaffUsers(@Param("excludeRole") UserRole excludeRole);
       
       // Search functionality
       @Query("SELECT u FROM User u WHERE u.role != :excludeRole AND " +
                 "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                 "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                 "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
       List<User> findStaffBySearchTerm(@Param("searchTerm") String searchTerm, 
                                                           @Param("excludeRole") UserRole excludeRole);

       @Query("SELECT u FROM User u WHERE u.role = :role AND " +
                 "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                 "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                 "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
       List<User> findCustomersBySearchTerm(@Param("searchTerm") String searchTerm, 
                                                                  @Param("role") UserRole role);
       
       // Count methods for statistics
       long countByRole(UserRole role);
       long countByStatus(UserStatus status);
       
       // Active users query
       @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE'")
       List<User> findActiveUsers();
       
       // Customer-specific queries
       @Query("SELECT u FROM User u WHERE u.role = 'CUSTOMER' AND u.status = 'ACTIVE'")
       List<User> findActiveCustomers();

       @Query("SELECT u FROM User u WHERE u.isSoftDeleted = true ORDER BY u.deletedAt DESC")
       List<User> findSoftDeletedUsers();

       @Query("SELECT u FROM User u WHERE u.isSoftDeleted = false AND u.role = :role")
       List<User> findActiveUsersByRole(@Param("role") UserRole role);
       List<User> findByRoleAndStatus(UserRole role, UserStatus status);
}