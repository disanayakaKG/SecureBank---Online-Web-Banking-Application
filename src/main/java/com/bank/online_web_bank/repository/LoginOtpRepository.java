package com.bank.online_web_bank.repository;

import com.bank.online_web_bank.entity.LoginOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface LoginOtpRepository extends JpaRepository<LoginOtp, Long> {
    
    Optional<LoginOtp> findByEmailAndOtpCodeAndIsUsedFalse(String email, String otpCode);
    
    Optional<LoginOtp> findFirstByEmailAndIsUsedFalseOrderByCreatedAtDesc(String email);
    
    @Modifying
    @Transactional
    @Query("UPDATE LoginOtp o SET o.isUsed = true WHERE o.email = :email AND o.isUsed = false")
    void invalidateOldOtps(String email);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM LoginOtp o WHERE o.expiresAt < :now")
    void deleteExpiredOtps(LocalDateTime now);
}
