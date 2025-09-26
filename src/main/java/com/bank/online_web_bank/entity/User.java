package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "users", 
       indexes = {
           @Index(name = "idx_email", columnList = "email"),
           @Index(name = "idx_nic_passport", columnList = "nicPassport"),
           @Index(name = "idx_user_role", columnList = "role")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "nic_passport", nullable = false, unique = true, length = 20)
    private String nicPassport;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "two_factor_enabled")
    @Builder.Default
    private Boolean twoFactorEnabled = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_soft_deleted", nullable = false)
    @Builder.Default
    private Boolean isSoftDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by_id")
    private Long deletedById;
    

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getInitials() {
        String firstInitial = (firstName != null && !firstName.isEmpty()) ? firstName.substring(0, 1).toUpperCase() : "";
        String lastInitial = (lastName != null && !lastName.isEmpty()) ? lastName.substring(0, 1).toUpperCase() : "";
        return firstInitial + lastInitial;
    }

    public String getDisplayName() {
        return getFullName() + " (" + email + ")";
    }

    public String getShortDisplayName() {
        return getFullName() + " <" + email + ">";
    }

    public boolean canLogin() {
        return this.status.canLogin();
    }


    public boolean isActive() {
        return this.status.isActive();
    }


    public boolean isStaff() {
        return this.role.isStaff();
    }


    public boolean isCustomer() {
        return this.role.isCustomer();
    }

    public boolean canManageStaff() {
        return this.role.canManageStaff();
    }

    public boolean canProcessTransactions() {
        return this.role.canProcessTransactions();
    }

    public boolean needsVerification() {
        return this.status.needsVerification();
    }

    public boolean isBlocked() {
        return this.status.isBlocked();
    }

    public String getRoleDisplayName() {
        return this.role.getDisplayName();
    }

    public String getStatusDisplayName() {
        return this.status.getDisplayName();
    }

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    public void setLastLogin(LocalDateTime now) {
        this.lastLogin = now;
    }
}