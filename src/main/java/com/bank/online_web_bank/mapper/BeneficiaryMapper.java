package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.AddBeneficiaryRequest;
import com.bank.online_web_bank.dto.request.UpdateBeneficiaryRequest;
import com.bank.online_web_bank.dto.response.BeneficiaryResponse;
import com.bank.online_web_bank.entity.Beneficiary;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.BeneficiaryStatus;
import com.bank.online_web_bank.enums.BeneficiaryType;

/**
 * BeneficiaryMapper - Simple and comprehensive mapper for Beneficiary entity
 * University Level Implementation for Sri Lankan banking system
 */
public class BeneficiaryMapper {
    
    // AddBeneficiaryRequest → Beneficiary entity
    public static Beneficiary toEntity(AddBeneficiaryRequest request, User user) {
        if (request == null || user == null) {
            return null;
        }
        
        return Beneficiary.builder()
                .user(user)
                .beneficiaryName(request.getBeneficiaryName())
                .beneficiaryAccountNumber(request.getBeneficiaryAccountNumber())
                .bankName(request.getBankName())
                .bankCode(request.getBankCode())
                .branchName(request.getBranchName())
                .beneficiaryType(request.getBeneficiaryType() != null ? request.getBeneficiaryType() : BeneficiaryType.EXTERNAL)
                .status(BeneficiaryStatus.ACTIVE)
                .nickname(request.getNickname())
                .email(request.getEmail())
                .phoneNumber(request.getNormalizedPhoneNumber())
                .notes(request.getNotes())
                .createdBy(user.getEmail())
                .build();
    }
    
    // Beneficiary entity → BeneficiaryResponse
    public static BeneficiaryResponse toResponse(Beneficiary beneficiary) {
        if (beneficiary == null) {
            return null;
        }
        
        return BeneficiaryResponse.builder()
                .beneficiaryId(beneficiary.getBeneficiaryId())
                .beneficiaryName(beneficiary.getBeneficiaryName())
                .beneficiaryAccountNumber(beneficiary.getBeneficiaryAccountNumber())
                .bankName(beneficiary.getBankName())
                .bankCode(beneficiary.getBankCode())
                .branchName(beneficiary.getBranchName())
                .beneficiaryType(beneficiary.getBeneficiaryType())
                .status(beneficiary.getStatus())
                .nickname(beneficiary.getNickname())
                .email(beneficiary.getEmail())
                .phoneNumber(beneficiary.getPhoneNumber())
                .notes(beneficiary.getNotes())
                .createdAt(beneficiary.getCreatedAt())
                .updatedAt(beneficiary.getUpdatedAt())
                .lastUsedAt(beneficiary.getLastUsedAt())
                .isActive(beneficiary.isActive())
                .canReceiveTransfer(beneficiary.canReceiveTransfer())
                .displayName(beneficiary.getDisplayName())
                .fullBankDetails(beneficiary.getFullBankDetails())
                .build();
    }
    
    // UpdateBeneficiaryRequest → Beneficiary entity (partial update)
    public static void updateEntity(Beneficiary existingBeneficiary, UpdateBeneficiaryRequest request) {
        if (existingBeneficiary == null || request == null) {
            return;
        }
        
        // Update beneficiary details
        if (request.getBeneficiaryName() != null) {
            existingBeneficiary.setBeneficiaryName(request.getBeneficiaryName());
        }
        
        if (request.getBankName() != null) {
            existingBeneficiary.setBankName(request.getBankName());
        }
        
        if (request.getBankCode() != null) {
            existingBeneficiary.setBankCode(request.getBankCode());
        }
        
        if (request.getBranchName() != null) {
            existingBeneficiary.setBranchName(request.getBranchName());
        }
        
        if (request.getNickname() != null) {
            existingBeneficiary.setNickname(request.getNickname());
        }
        
        if (request.getEmail() != null) {
            existingBeneficiary.setEmail(request.getEmail());
        }
        
        if (request.hasPhoneNumber()) {
            existingBeneficiary.setPhoneNumber(request.getNormalizedPhoneNumber());
        }
        
        if (request.getNotes() != null) {
            existingBeneficiary.setNotes(request.getNotes());
        }
        
        // Update status if provided
        if (request.getStatus() != null) {
            existingBeneficiary.setStatus(request.getStatus());
        }
    }
    
    // Helper method for validation
    public static boolean isValidBeneficiaryRequest(AddBeneficiaryRequest request) {
        if (request == null) {
            return false;
        }
        
        // Basic validation
        if (request.getBeneficiaryName() == null || request.getBeneficiaryName().trim().isEmpty()) {
            return false;
        }
        
        if (request.getBeneficiaryAccountNumber() == null || request.getBeneficiaryAccountNumber().trim().isEmpty()) {
            return false;
        }
        
        if (request.getBankName() == null || request.getBankName().trim().isEmpty()) {
            return false;
        }
        
        // Sri Lankan specific validation
        return request.isValidForSriLankanBanking();
    }
    
    // Helper method to check if beneficiary can be updated by user
    public static boolean canUpdateBeneficiary(Beneficiary beneficiary, User user) {
        if (beneficiary == null || user == null) {
            return false;
        }
        
        // Users can only update their own beneficiaries
        return beneficiary.getUser().getUserId().equals(user.getUserId());
    }
    
    // Helper method to check if beneficiary can be deleted
    public static boolean canDeleteBeneficiary(Beneficiary beneficiary, User user) {
        if (beneficiary == null || user == null) {
            return false;
        }
        
        // Users can only delete their own beneficiaries
        if (!beneficiary.getUser().getUserId().equals(user.getUserId())) {
            return false;
        }
        
        // Cannot delete if recently used (within last 24 hours)
        if (beneficiary.getLastUsedAt() != null) {
            long hoursSinceLastUse = java.time.Duration.between(
                beneficiary.getLastUsedAt(), 
                java.time.LocalDateTime.now()
            ).toHours();
            
            return hoursSinceLastUse > 24;
        }
        
        return true;
    }
    
    // Helper method for determining transfer fees
    public static boolean hasTransferFee(Beneficiary beneficiary) {
        if (beneficiary == null) {
            return false;
        }
        
        return beneficiary.getBeneficiaryType().hasTransferFee();
    }
    
    // Helper method for verification requirements
    public static boolean requiresVerification(AddBeneficiaryRequest request) {
        if (request == null) {
            return false;
        }
        
        // International transfers require additional verification
        if (request.getBeneficiaryType() == BeneficiaryType.INTERNATIONAL) {
            return true;
        }
        
        // High-value beneficiaries might require verification
        return request.isHighValueBeneficiary();
    }
    
    // Convert to summary response (for listing views)
    public static BeneficiaryResponse toSummaryResponse(Beneficiary beneficiary) {
        if (beneficiary == null) {
            return null;
        }
        
        return BeneficiaryResponse.builder()
                .beneficiaryId(beneficiary.getBeneficiaryId())
                .beneficiaryName(beneficiary.getBeneficiaryName())
                .beneficiaryAccountNumber(beneficiary.getBeneficiaryAccountNumber())
                .bankName(beneficiary.getBankName())
                .beneficiaryType(beneficiary.getBeneficiaryType())
                .status(beneficiary.getStatus())
                .nickname(beneficiary.getNickname())
                .lastUsedAt(beneficiary.getLastUsedAt())
                .isActive(beneficiary.isActive())
                .canReceiveTransfer(beneficiary.canReceiveTransfer())
                .displayName(beneficiary.getDisplayName())
                .build();
    }
    
    // Helper method to update last used timestamp
    public static void markAsUsed(Beneficiary beneficiary) {
        if (beneficiary != null) {
            beneficiary.updateLastUsed();
        }
    }
    
    // Helper method for status management
    public static void updateStatus(Beneficiary beneficiary, BeneficiaryStatus newStatus) {
        if (beneficiary == null || newStatus == null) {
            return;
        }
        
        switch (newStatus) {
            case ACTIVE:
                beneficiary.activate();
                break;
            case INACTIVE:
                beneficiary.deactivate();
                break;
            case BLOCKED:
                beneficiary.block();
                break;
            default:
                beneficiary.setStatus(newStatus);
                break;
        }
    }
}
