package com.bank.online_web_bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.AccountRequest;
import com.bank.online_web_bank.entity.AccountRequest.AccountRequestStatus;

import java.util.List;

@Repository
public interface AccountRequestRepository extends JpaRepository<AccountRequest, Long> {
    
    List<AccountRequest> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
    
    List<AccountRequest> findByStatusOrderByCreatedAtDesc(AccountRequestStatus status);
}
