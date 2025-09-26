package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.SupportTicket;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.enums.TicketPriority;
import com.bank.online_web_bank.enums.TicketType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * SupportTicketService - University Level Interface
 * Comprehensive customer support ticket management system
 * Handles ticket lifecycle, assignment, escalation, and reporting
 */
public interface SupportTicketService {
    
    // ========== TICKET CREATION & MANAGEMENT ==========
    
    /**
     * Create a new support ticket
     */
    SupportTicket createTicket(TicketType ticketType, TicketPriority priority, String subject, 
                              String description, User customer);
    
    /**
     * Create ticket by staff on behalf of customer
     */
    SupportTicket createTicketByStaff(TicketType ticketType, TicketPriority priority, String subject, 
                                     String description, User customer, User createdBy);
    
    /**
     * Update ticket information
     */
    SupportTicket updateTicket(Long ticketId, String subject, String description, 
                              TicketPriority priority, User updatedBy);
    
    /**
     * Close ticket
     */
    SupportTicket closeTicket(Long ticketId, String resolution, User closedBy);
    
    /**
     * Reopen closed ticket
     */
    SupportTicket reopenTicket(Long ticketId, String reason, User reopenedBy);
    
    /**
     * Cancel ticket
     */
    SupportTicket cancelTicket(Long ticketId, String reason, User cancelledBy);
    
    // ========== TICKET ASSIGNMENT ==========
    
    /**
     * Assign ticket to support staff
     */
    SupportTicket assignTicket(Long ticketId, User assignedTo, User assignedBy);
    
    /**
     * Reassign ticket to different staff
     */
    SupportTicket reassignTicket(Long ticketId, User newAssignee, String reason, User reassignedBy);
    
    /**
     * Unassign ticket (back to queue)
     */
    SupportTicket unassignTicket(Long ticketId, String reason, User unassignedBy);
    
    /**
     * Auto-assign tickets based on workload
     */
    void autoAssignTickets();
    
    // ========== TICKET RETRIEVAL ==========
    
    /**
     * Get ticket by ID
     */
    SupportTicket getTicketById(Long ticketId);
    
    /**
     * Get ticket by ticket number
     */
    SupportTicket getTicketByNumber(String ticketNumber);
    
    /**
     * Get customer tickets
     */
    Page<SupportTicket> getCustomerTickets(User customer, Pageable pageable);
    
    /**
     * Get tickets assigned to staff
     */
    Page<SupportTicket> getAssignedTickets(User assignedTo, Pageable pageable);
    
    /**
     * Get unassigned tickets
     */
    List<SupportTicket> getUnassignedTickets();
    
    /**
     * Get tickets by status
     */
    Page<SupportTicket> getTicketsByStatus(TicketStatus status, Pageable pageable);
    
    /**
     * Get tickets by priority
     */
    Page<SupportTicket> getTicketsByPriority(TicketPriority priority, Pageable pageable);
    
    /**
     * Get tickets by type
     */
    Page<SupportTicket> getTicketsByType(TicketType ticketType, Pageable pageable);
    
    // ========== TICKET WORKFLOW ==========
    
    /**
     * Update ticket status
     */
    SupportTicket updateTicketStatus(Long ticketId, TicketStatus newStatus, String comments, User updatedBy);
    
    /**
     * Add response to ticket
     */
    SupportTicket addTicketResponse(Long ticketId, String response, User respondedBy);
    
    /**
     * Escalate ticket
     */
    SupportTicket escalateTicket(Long ticketId, String reason, User escalatedBy);
    
    /**
     * Mark ticket as resolved
     */
    SupportTicket resolveTicket(Long ticketId, String resolution, User resolvedBy);
    
    // ========== TICKET SEARCH & FILTERING ==========
    
    /**
     * Search tickets by keyword
     */
    List<SupportTicket> searchTickets(String keyword);
    
    /**
     * Filter tickets by criteria
     */
    Page<SupportTicket> filterTickets(TicketStatus status, TicketPriority priority, TicketType type, 
                                     LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Get overdue tickets
     */
    List<SupportTicket> getOverdueTickets();
    
    /**
     * Get high priority open tickets
     */
    List<SupportTicket> getHighPriorityOpenTickets();
    
    // ========== TICKET ANALYTICS ==========
    
    /**
     * Get ticket statistics
     */
    Map<String, Object> getTicketStatistics();
    
    /**
     * Get resolution time analytics
     */
    Map<String, Object> getResolutionTimeAnalytics();
    
    /**
     * Get staff performance metrics
     */
    Map<String, Object> getStaffPerformanceMetrics(User staff);
    
    /**
     * Get customer satisfaction metrics
     */
    Map<String, Object> getCustomerSatisfactionMetrics();
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Generate unique ticket number
     */
    String generateTicketNumber();
    
    /**
     * Check if user can view ticket
     */
    boolean canViewTicket(Long ticketId, User user);
    
    /**
     * Check if user can modify ticket
     */
    boolean canModifyTicket(Long ticketId, User user);
    
    /**
     * Get available support staff for assignment
     */
    List<User> getAvailableSupportStaff();

    Page<SupportTicket> getAllTickets(Pageable pageable);
}