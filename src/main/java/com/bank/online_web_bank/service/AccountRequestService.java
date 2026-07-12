package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.AccountRequestCreate;
import com.bank.online_web_bank.dto.response.AccountRequestResponse;
import com.bank.online_web_bank.entity.User;

import java.util.List;

public interface AccountRequestService {
    
    AccountRequestResponse createRequest(Long userId, AccountRequestCreate request);
    
    List<AccountRequestResponse> getCustomerRequests(Long userId);
    
    List<AccountRequestResponse> getPendingRequests();
    
    AccountRequestResponse approveRequest(Long requestId, String comments, User adminUser);
    
    AccountRequestResponse rejectRequest(Long requestId, String comments, User adminUser);
}
