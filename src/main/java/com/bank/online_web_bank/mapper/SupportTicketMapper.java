package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.CreateSupportTicketRequest;
import com.bank.online_web_bank.dto.request.UpdateSupportTicketRequest;
import com.bank.online_web_bank.dto.response.SupportTicketResponse;
import com.bank.online_web_bank.entity.SupportTicket;
import com.bank.online_web_bank.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class SupportTicketMapper {
    
    // CreateSupportTicketRequest → SupportTicket entity
    public static SupportTicket toEntity(CreateSupportTicketRequest request, User customer, String ticketNumber) {
        if (request == null || customer == null) {
            return null;
        }
        
        return SupportTicket.builder()
                .ticketNumber(ticketNumber)
                .subject(request.getSubject())
                .description(request.getDescription())
                .type(request.getTicketType())
                .priority(request.getPriority())
                .customer(customer)
                .createdBy(customer)
                .contactPhone(request.getContactPhone())
                .preferredContactMethod(request.getPreferredContactMethod() != null ? 
                                      request.getPreferredContactMethod() : "EMAIL")
                .languagePreference(request.getLanguagePreference() != null ? 
                                  request.getLanguagePreference() : "EN")
                .isEscalated(false)
                .build();
    }
    
    // SupportTicket entity → SupportTicketResponse
    public static SupportTicketResponse toResponse(SupportTicket ticket) {
        if (ticket == null) {
            return null;
        }
        
        return SupportTicketResponse.builder()
                .ticketId(ticket.getTicketId())
                .ticketNumber(ticket.getTicketNumber())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .type(ticket.getType())
                .priority(ticket.getPriority())
                .status(ticket.getStatus())
                
                // Customer information
                .customerId(ticket.getCustomer().getUserId())
                .customerName(ticket.getCustomer().getFullName())
                .customerEmail(ticket.getCustomer().getEmail())
                
                // Staff assignment
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getUserId() : null)
                .assignedToName(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : null)
                .assignedToEmail(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getEmail() : null)
                
                .createdById(ticket.getCreatedBy() != null ? ticket.getCreatedBy().getUserId() : null)
                .createdByName(ticket.getCreatedBy() != null ? ticket.getCreatedBy().getFullName() : null)
                
                // Resolution information
                .resolution(ticket.getResolution())
                .internalNotes(ticket.getInternalNotes())
                .customerFeedback(ticket.getCustomerFeedback())
                .satisfactionRating(ticket.getSatisfactionRating())
                
                // Timestamps
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .firstResponseAt(ticket.getFirstResponseAt())
                .slaDueDate(ticket.getSlaDueDate())
                
                // Escalation information
                .isEscalated(ticket.getIsEscalated())
                .escalatedAt(ticket.getEscalatedAt())
                .escalatedToId(ticket.getEscalatedTo() != null ? ticket.getEscalatedTo().getUserId() : null)
                .escalatedToName(ticket.getEscalatedTo() != null ? ticket.getEscalatedTo().getFullName() : null)
                
                // Contact preferences
                .contactPhone(ticket.getContactPhone())
                .preferredContactMethod(ticket.getPreferredContactMethod())
                .languagePreference(ticket.getLanguagePreference())
                
                // Computed fields
                .ageFormatted(ticket.getFormattedAge())
                .responseTimeFormatted(formatResponseTime(ticket))
                .resolutionTimeFormatted(formatResolutionTime(ticket))
                .isOverdue(ticket.isOverdue())
                .needsAttention(ticket.needsEscalation())
                
                .build();
    }
    
    // Update SupportTicket with UpdateSupportTicketRequest
    public static void updateEntity(SupportTicket ticket, UpdateSupportTicketRequest request) {
        if (ticket == null || request == null) {
            return;
        }
        
        // Update basic fields
        if (request.hasSubjectUpdate()) {
            ticket.setSubject(request.getSubject());
        }
        
        if (request.hasDescriptionUpdate()) {
            ticket.setDescription(request.getDescription());
        }
        
        if (request.hasPriorityUpdate()) {
            ticket.setPriority(request.getPriority());
        }
        
        if (request.hasStatusUpdate()) {
            ticket.setStatus(request.getStatus());
        }
        
        // Update notes and feedback
        if (request.hasInternalNotes()) {
            String existingNotes = ticket.getInternalNotes() != null ? ticket.getInternalNotes() : "";
            ticket.setInternalNotes(existingNotes + "\n" + request.getInternalNotes());
        }
        
        if (request.hasResolution()) {
            ticket.setResolution(request.getResolution());
        }
        
        if (request.hasCustomerFeedback()) {
            ticket.setCustomerFeedback(request.getCustomerFeedback());
        }
        
        if (request.hasValidSatisfactionRating()) {
            ticket.setSatisfactionRating(request.getSatisfactionRating());
        }
    }
    
    // Convert list of tickets to response list
    public static List<SupportTicketResponse> toResponseList(List<SupportTicket> tickets) {
        if (tickets == null) {
            return null;
        }
        
        return tickets.stream()
                .map(SupportTicketMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // Create summary response for listing views
    public static SupportTicketResponse toSummaryResponse(SupportTicket ticket) {
        if (ticket == null) {
            return null;
        }
        
        return SupportTicketResponse.builder()
                .ticketId(ticket.getTicketId())
                .ticketNumber(ticket.getTicketNumber())
                .subject(ticket.getSubject())
                .type(ticket.getType())
                .priority(ticket.getPriority())
                .status(ticket.getStatus())
                .customerName(ticket.getCustomer().getFullName())
                .assignedToName(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : null)
                .createdAt(ticket.getCreatedAt())
                .slaDueDate(ticket.getSlaDueDate())
                .isEscalated(ticket.getIsEscalated())
                .isOverdue(ticket.isOverdue())
                .ageFormatted(ticket.getFormattedAge())
                .build();
    }
    
    // Customer view response (limited information)
    public static SupportTicketResponse toCustomerResponse(SupportTicket ticket) {
        SupportTicketResponse response = toResponse(ticket);
        
        if (response != null) {
            // Keep internalNotes so customers can see support staff replies
            // response.setInternalNotes(null); // Don't remove - customers need to see replies
            
            // Remove other sensitive staff information
            response.setAssignedToEmail(null);
            response.setEscalatedToId(null);
            response.setEscalatedToName(null);
        }
        
        return response;
    }
    
    // Staff view response (full information)
    public static SupportTicketResponse toStaffResponse(SupportTicket ticket) {
        return toResponse(ticket); // Staff can see all information
    }
    
    // Helper method to format response time
    private static String formatResponseTime(SupportTicket ticket) {
        if (ticket.getFirstResponseAt() == null) {
            return "No response yet";
        }
        
        long hours = ticket.getResponseTimeInHours();
        if (hours < 24) {
            return hours + " hours";
        } else {
            return (hours / 24) + " days";
        }
    }
    
    // Helper method to format resolution time
    private static String formatResolutionTime(SupportTicket ticket) {
        if (ticket.getResolvedAt() == null) {
            return "Not resolved yet";
        }
        
        long hours = ticket.getResolutionTimeInHours();
        if (hours < 24) {
            return hours + " hours";
        } else {
            return (hours / 24) + " days";
        }
    }
    
    // Validation helper for ticket creation
    public static boolean isValidCreateRequest(CreateSupportTicketRequest request) {
        if (request == null) {
            return false;
        }
        
        // Basic validation
        if (request.getTicketType() == null || request.getPriority() == null) {
            return false;
        }
        
        if (request.getSubject() == null || request.getSubject().trim().isEmpty()) {
            return false;
        }
        
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            return false;
        }
        
        // Validate contact preferences
        if (!request.hasValidContactMethod() || !request.hasValidLanguagePreference()) {
            return false;
        }
        
        return true;
    }
    
    // Validation helper for ticket updates
    public static boolean isValidUpdateRequest(UpdateSupportTicketRequest request) {
        if (request == null) {
            return false;
        }
        
        // At least one field should be updated
        return request.hasAnyUpdate();
    }
    
    // Helper method to determine if ticket needs immediate attention
    public static boolean needsImmediateAttention(SupportTicket ticket) {
        if (ticket == null) {
            return false;
        }
        
        return ticket.isHighPriority() || ticket.isOverdue() || ticket.needsEscalation();
    }
    
    // Helper method to calculate SLA compliance
    public static boolean isSLACompliant(SupportTicket ticket) {
        if (ticket == null || ticket.getSlaDueDate() == null) {
            return true; // Assume compliant if no SLA set
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // If resolved, check if it was resolved within SLA
        if (ticket.getResolvedAt() != null) {
            return ticket.getResolvedAt().isBefore(ticket.getSlaDueDate()) || 
                   ticket.getResolvedAt().isEqual(ticket.getSlaDueDate());
        }
        
        // If not resolved, check if still within SLA time
        return now.isBefore(ticket.getSlaDueDate()) || now.isEqual(ticket.getSlaDueDate());
    }
    
    // Helper method to determine auto-assignment priority
    public static int getAssignmentPriority(SupportTicket ticket) {
        if (ticket == null || ticket.getPriority() == null) {
            return 0;
        }
        
        int priority = ticket.getPriority().getPriorityLevel();
        
        // Boost priority for overdue tickets
        if (ticket.isOverdue()) {
            priority += 2;
        }
        
        // Boost priority for escalated tickets
        if (Boolean.TRUE.equals(ticket.getIsEscalated())) {
            priority += 1;
        }
        
        return Math.min(priority, 10); // Cap at 10
    }
}
