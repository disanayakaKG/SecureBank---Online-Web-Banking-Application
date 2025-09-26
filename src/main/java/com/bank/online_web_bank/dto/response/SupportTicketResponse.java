package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.enums.TicketPriority;
import com.bank.online_web_bank.enums.TicketType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * SupportTicketResponse - Comprehensive DTO for support ticket responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SupportTicketResponse {
    
    // Ticket identification
    private Long ticketId;
    private String ticketNumber;
    private String subject;
    private String description;
    
    // Classification
    private TicketType type;
    private TicketPriority priority;
    private TicketStatus status;
    
    // Customer information
    private Long customerId;
    private String customerName;
    private String customerEmail;
    
    // Staff assignment
    private Long assignedToId;
    private String assignedToName;
    private String assignedToEmail;
    
    private Long createdById;
    private String createdByName;
    
    // Resolution information
    private String resolution;
    private String internalNotes;
    private String customerFeedback;
    private Integer satisfactionRating;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime resolvedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime firstResponseAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime slaDueDate;
    
    // Escalation information
    private Boolean isEscalated;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime escalatedAt;
    
    private Long escalatedToId;
    private String escalatedToName;
    
    // Contact preferences
    private String contactPhone;
    private String preferredContactMethod;
    private String languagePreference;
    
    // Response history
    private List<TicketResponseInfo> responses;
    
    // Computed fields for display
    private String ageFormatted;
    private String responseTimeFormatted;
    private String resolutionTimeFormatted;
    private Boolean isOverdue;
    private Boolean needsAttention;
    
    // Helper methods for display
    public String getTypeDisplayName() {
        return type != null ? type.getDisplayName() : "Unknown";
    }
    
    public String getPriorityDisplayName() {
        return priority != null ? priority.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public boolean isOpen() {
        return status != null && status.isOpen();
    }
    
    public boolean isClosed() {
        return status != null && status.isClosed();
    }
    
    public boolean isResolved() {
        return status != null && status.isResolved();
    }
    
    public boolean isInProgress() {
        return status != null && status.isInProgress();
    }
    
    public boolean isHighPriority() {
        return priority != null && (priority.isHigh() || priority.isCritical() || priority.isUrgent());
    }
    
    public boolean hasAssignee() {
        return assignedToId != null;
    }
    
    public boolean hasResolution() {
        return resolution != null && !resolution.trim().isEmpty();
    }
    
    public boolean hasCustomerFeedback() {
        return customerFeedback != null && !customerFeedback.trim().isEmpty();
    }
    
    public boolean hasSatisfactionRating() {
        return satisfactionRating != null;
    }
    
    public String getPriorityColor() {
        if (priority == null) return "gray";
        switch (priority) {
            case URGENT: return "red";
            case CRITICAL: return "darkred";
            case HIGH: return "orange";
            case MEDIUM: return "yellow";
            case LOW: return "green";
            default: return "gray";
        }
    }
    
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case OPEN: return "blue";
            case IN_PROGRESS: return "orange";
            case PENDING_CUSTOMER: return "yellow";
            case RESOLVED: return "green";
            case CLOSED: return "gray";
            case ESCALATED: return "red";
            default: return "gray";
        }
    }
    
    public String getFormattedSatisfactionRating() {
        if (satisfactionRating == null) return "Not rated";
        return "★".repeat(satisfactionRating) + "☆".repeat(5 - satisfactionRating) + 
               " (" + satisfactionRating + "/5)";
    }
    
    public boolean canBeEscalated() {
        return status != null && status.canBeEscalated() && !Boolean.TRUE.equals(isEscalated);
    }
    
    public boolean canBeClosed() {
        return status != null && (status.canBeClosed() || status.isResolved());
    }
    
    public boolean canBeReopened() {
        return status != null && status.canBeReopened();
    }
    
    public int getDaysOpen() {
        if (createdAt == null) return 0;
        LocalDateTime endTime = closedAt != null ? closedAt : LocalDateTime.now();
        return (int) java.time.Duration.between(createdAt, endTime).toDays();
    }
    
    public String getShortDescription() {
        if (description == null) return "";
        return description.length() > 100 ? description.substring(0, 97) + "..." : description;
    }
    
    // Inner class for response information
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketResponseInfo {
        private String respondedBy;
        private String response;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime respondedAt;
        
        private Boolean isStaffResponse;
    }
}
