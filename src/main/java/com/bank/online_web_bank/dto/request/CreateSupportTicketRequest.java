package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.TicketType;
import com.bank.online_web_bank.enums.TicketPriority;

import jakarta.validation.constraints.*;

/**
 * CreateSupportTicketRequest - DTO for creating support tickets
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSupportTicketRequest {
    
    @NotNull(message = "Ticket type is required")
    private TicketType ticketType;
    
    @NotNull(message = "Priority is required")
    private TicketPriority priority;
    
    @NotBlank(message = "Subject is required")
    @Size(max = 200, message = "Subject cannot exceed 200 characters")
    private String subject;
    
    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;
    
    // Optional contact preferences
    @Size(max = 20, message = "Contact phone cannot exceed 20 characters")
    private String contactPhone;
    
    @Size(max = 20, message = "Preferred contact method cannot exceed 20 characters")
    private String preferredContactMethod; // EMAIL, PHONE, SMS
    
    @Size(max = 10, message = "Language preference cannot exceed 10 characters")
    private String languagePreference; // EN, SI, TA
    
    // Validation helper methods
    public boolean hasContactPhone() {
        return contactPhone != null && !contactPhone.trim().isEmpty();
    }
    
    public boolean hasValidContactMethod() {
        if (preferredContactMethod == null) return true;
        return preferredContactMethod.matches("^(EMAIL|PHONE|SMS)$");
    }
    
    public boolean hasValidLanguagePreference() {
        if (languagePreference == null) return true;
        return languagePreference.matches("^(EN|SI|TA)$");
    }
    
    public boolean isUrgent() {
        return priority == TicketPriority.URGENT || priority == TicketPriority.CRITICAL;
    }
    
    public boolean requiresImmediateAttention() {
        return ticketType == TicketType.ACCOUNT_ISSUE || 
               ticketType == TicketType.TRANSACTION_PROBLEM ||
               isUrgent();
    }
}
