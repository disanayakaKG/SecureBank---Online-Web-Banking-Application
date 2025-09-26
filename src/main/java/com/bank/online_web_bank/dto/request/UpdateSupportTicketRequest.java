package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.enums.TicketPriority;

import jakarta.validation.constraints.Size;

/**
 * UpdateSupportTicketRequest - DTO for updating support tickets
 * University Level Implementation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSupportTicketRequest {
    
    @Size(max = 200, message = "Subject cannot exceed 200 characters")
    private String subject;
    
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;
    
    private TicketPriority priority;
    
    private TicketStatus status;
    
    @Size(max = 2000, message = "Response cannot exceed 2000 characters")
    private String response;
    
    @Size(max = 1000, message = "Internal notes cannot exceed 1000 characters")
    private String internalNotes;
    
    @Size(max = 2000, message = "Resolution cannot exceed 2000 characters")
    private String resolution;
    
    // Customer feedback fields
    @Size(max = 1000, message = "Customer feedback cannot exceed 1000 characters")
    private String customerFeedback;
    
    private Integer satisfactionRating; // 1-5 scale
    
    // Validation helper methods
    public boolean hasSubjectUpdate() {
        return subject != null && !subject.trim().isEmpty();
    }
    
    public boolean hasDescriptionUpdate() {
        return description != null && !description.trim().isEmpty();
    }
    
    public boolean hasPriorityUpdate() {
        return priority != null;
    }
    
    public boolean hasStatusUpdate() {
        return status != null;
    }
    
    public boolean hasResponse() {
        return response != null && !response.trim().isEmpty();
    }
    
    public boolean hasInternalNotes() {
        return internalNotes != null && !internalNotes.trim().isEmpty();
    }
    
    public boolean hasResolution() {
        return resolution != null && !resolution.trim().isEmpty();
    }
    
    public boolean hasCustomerFeedback() {
        return customerFeedback != null && !customerFeedback.trim().isEmpty();
    }
    
    public boolean hasValidSatisfactionRating() {
        return satisfactionRating != null && satisfactionRating >= 1 && satisfactionRating <= 5;
    }
    
    public boolean hasAnyUpdate() {
        return hasSubjectUpdate() || hasDescriptionUpdate() || hasPriorityUpdate() || 
               hasStatusUpdate() || hasResponse() || hasInternalNotes() || 
               hasResolution() || hasCustomerFeedback() || hasValidSatisfactionRating();
    }
}
