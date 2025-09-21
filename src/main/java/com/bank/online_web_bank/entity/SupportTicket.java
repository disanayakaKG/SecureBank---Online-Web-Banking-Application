package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.TicketPriority;
import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.enums.TicketType;

import java.time.LocalDateTime;

/**
 * SupportTicket Entity - Following your existing business logic
 * 
 * Customer support system for handling banking queries and issues
 * University level implementation with Sri Lankan banking context
 */
@Entity
@Table(name = "support_tickets", 
       indexes = {
           @Index(name = "idx_ticket_number", columnList = "ticketNumber"),
           @Index(name = "idx_customer_id", columnList = "customer_id"),
           @Index(name = "idx_ticket_status", columnList = "status"),
           @Index(name = "idx_ticket_priority", columnList = "priority"),
           @Index(name = "idx_assigned_to", columnList = "assigned_to"),
           @Index(name = "idx_created_date", columnList = "createdAt")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class SupportTicket {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;
    
    // Unique ticket number (matches your existing logic)
    @Column(name = "ticket_number", unique = true, nullable = false, length = 20)
    private String ticketNumber; // TKT001, TKT002, etc.
    
    // Ticket details
    @Column(name = "subject", nullable = false, length = 200)
    private String subject;
    
    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false)
    private TicketType type; // ACCOUNT_ISSUE, TRANSACTION_PROBLEM, etc.
    
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private TicketPriority priority = TicketPriority.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TicketStatus status = TicketStatus.OPEN;
    
    // User relationships (matches your existing controller logic)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    private User customer; // Customer who created the ticket
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    @ToString.Exclude
    private User assignedTo; // Support staff assigned to handle ticket
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    @ToString.Exclude
    private User createdBy; // Staff who created ticket (if created by staff for customer)
    
    // Resolution details
    @Column(name = "resolution", columnDefinition = "TEXT")
    private String resolution; // Solution provided by support staff
    
    @Column(name = "internal_notes", columnDefinition = "TEXT")
    private String internalNotes; // Staff notes not visible to customer
    
    @Column(name = "customer_feedback", columnDefinition = "TEXT")
    private String customerFeedback; // Customer satisfaction feedback
    
    @Column(name = "satisfaction_rating")
    private Integer satisfactionRating; // 1-5 rating from customer
    
    // Timing and SLA tracking
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt; // When ticket was resolved
    
    @Column(name = "closed_at")
    private LocalDateTime closedAt; // When ticket was closed
    
    @Column(name = "first_response_at")
    private LocalDateTime firstResponseAt; // When staff first responded
    
    // SLA and escalation (Sri Lankan banking context)
    @Column(name = "sla_due_date")
    private LocalDateTime slaDueDate; // When response is due based on priority
    
    @Column(name = "is_escalated", nullable = false)
    @Builder.Default
    private Boolean isEscalated = false; // If ticket was escalated to senior staff
    
    @Column(name = "escalated_at")
    private LocalDateTime escalatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalated_to")
    @ToString.Exclude
    private User escalatedTo; // Senior staff who received escalation
    
    // Contact information and preferences
    @Column(name = "contact_phone", length = 20)
    private String contactPhone; // Customer's preferred contact number
    
    @Column(name = "preferred_contact_method", length = 20)
    @Builder.Default
    private String preferredContactMethod = "EMAIL"; // EMAIL, PHONE, SMS
    
    @Column(name = "language_preference", length = 10)
    @Builder.Default
    private String languagePreference = "EN"; // EN, SI, TA (Sri Lankan languages)
    
    // Helper methods for business logic
    public boolean isOpen() {
        return this.status == TicketStatus.OPEN || this.status == TicketStatus.IN_PROGRESS;
    }

    public boolean isClosed() {
        return this.status == TicketStatus.CLOSED || this.status == TicketStatus.RESOLVED;
    }

    public boolean isOverdue() {
        return this.slaDueDate != null && LocalDateTime.now().isAfter(this.slaDueDate) && isOpen();
    }

    public boolean isHighPriority() {
        return this.priority == TicketPriority.HIGH || this.priority == TicketPriority.CRITICAL;
    }

    public long getAgeInHours() {
        return java.time.Duration.between(this.createdAt, LocalDateTime.now()).toHours();
    }

    public long getResponseTimeInHours() {
        if (this.firstResponseAt == null) {
            return -1; // No response yet
        }
        return java.time.Duration.between(this.createdAt, this.firstResponseAt).toHours();
    }

    public long getResolutionTimeInHours() {
        if (this.resolvedAt == null) {
            return -1; // Not resolved yet
        }
        return java.time.Duration.between(this.createdAt, this.resolvedAt).toHours();
    }

    public void markAsResolved(String resolutionText, User resolvedBy) {
        this.status = TicketStatus.RESOLVED;
        this.resolution = resolutionText;
        this.resolvedAt = LocalDateTime.now();
        this.assignedTo = resolvedBy;
    }

    public void escalate(User escalatedToUser) {
        this.isEscalated = true;
        this.escalatedAt = LocalDateTime.now();
        this.escalatedTo = escalatedToUser;
        this.priority = TicketPriority.HIGH; // Auto-upgrade priority on escalation
    }

    public void recordFirstResponse() {
        if (this.firstResponseAt == null) {
            this.firstResponseAt = LocalDateTime.now();
            this.status = TicketStatus.IN_PROGRESS;
        }
    }

    public void addCustomerFeedback(String feedback, Integer rating) {
        this.customerFeedback = feedback;
        this.satisfactionRating = rating;
        if (this.status == TicketStatus.RESOLVED) {
            this.status = TicketStatus.CLOSED;
            this.closedAt = LocalDateTime.now();
        }
    }

    public String getFormattedAge() {
        long hours = getAgeInHours();
        if (hours < 24) {
            return hours + " hours ago";
        } else {
            return (hours / 24) + " days ago";
        }
    }

    public boolean needsEscalation() {
        // Escalate if overdue and high priority, or if open for more than 72 hours
        return (isOverdue() && isHighPriority()) || getAgeInHours() > 72;
    }
}