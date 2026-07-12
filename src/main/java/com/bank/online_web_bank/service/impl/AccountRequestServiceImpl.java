package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.AccountRequestCreate;
import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.response.AccountRequestResponse;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.entity.AccountRequest;
import com.bank.online_web_bank.entity.AccountRequest.AccountRequestStatus;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.repository.AccountRequestRepository;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.service.AccountRequestService;
import com.bank.online_web_bank.service.AccountService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AccountRequestServiceImpl implements AccountRequestService {

    @Autowired
    private AccountRequestRepository accountRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountService accountService;

    @Override
    public AccountRequestResponse createRequest(Long userId, AccountRequestCreate request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));

        if (!user.isActive()) {
            throw new ValidationException("Only active users can request accounts");
        }

        // Validate initial deposit
        CreateAccountRequest dummyRequest = CreateAccountRequest.builder()
                .accountType(request.getAccountType())
                .initialDeposit(request.getInitialDeposit())
                .build();
        
        if (!dummyRequest.meetsMinimumDeposit()) {
            throw new ValidationException("Initial deposit does not meet the minimum required amount of Rs. " + 
                    dummyRequest.getMinimumRequiredDeposit());
        }

        AccountRequest accountRequest = AccountRequest.builder()
                .user(user)
                .accountType(request.getAccountType())
                .initialDeposit(request.getInitialDeposit())
                .status(AccountRequestStatus.PENDING)
                .build();

        AccountRequest saved = accountRequestRepository.save(accountRequest);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountRequestResponse> getCustomerRequests(Long userId) {
        return accountRequestRepository.findByUser_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountRequestResponse> getPendingRequests() {
        return accountRequestRepository.findByStatusOrderByCreatedAtDesc(AccountRequestStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccountRequestResponse approveRequest(Long requestId, String comments, User adminUser) {
        AccountRequest request = accountRequestRepository.findById(requestId)
                .orElseThrow(() -> new ValidationException("Account request not found"));

        if (request.getStatus() != AccountRequestStatus.PENDING) {
            throw new ValidationException("Only pending requests can be approved");
        }

        request.setStatus(AccountRequestStatus.APPROVED);
        request.setAdminComments(comments);

        // Build the CreateAccountRequest for accountService
        CreateAccountRequest createAccountRequest = CreateAccountRequest.builder()
                .accountType(request.getAccountType())
                .initialDeposit(request.getInitialDeposit())
                .isJointAccount(false)
                .smsAlerts(true)
                .emailAlerts(true)
                .onlineAccess(true)
                .preferredBranch("Online Banking")
                .build();

        // Create the actual account
        accountService.createAccount(request.getUser().getUserId(), createAccountRequest, adminUser);

        AccountRequest saved = accountRequestRepository.save(request);
        return mapToResponse(saved);
    }

    @Override
    public AccountRequestResponse rejectRequest(Long requestId, String comments, User adminUser) {
        AccountRequest request = accountRequestRepository.findById(requestId)
                .orElseThrow(() -> new ValidationException("Account request not found"));

        if (request.getStatus() != AccountRequestStatus.PENDING) {
            throw new ValidationException("Only pending requests can be rejected");
        }

        request.setStatus(AccountRequestStatus.REJECTED);
        request.setAdminComments(comments);

        AccountRequest saved = accountRequestRepository.save(request);
        return mapToResponse(saved);
    }

    private AccountRequestResponse mapToResponse(AccountRequest request) {
        return AccountRequestResponse.builder()
                .id(request.getId())
                .userId(request.getUser().getUserId())
                .userEmail(request.getUser().getEmail())
                .userFullName(request.getUser().getFullName())
                .accountType(request.getAccountType().name())
                .initialDeposit(request.getInitialDeposit())
                .status(request.getStatus().name())
                .adminComments(request.getAdminComments())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}
