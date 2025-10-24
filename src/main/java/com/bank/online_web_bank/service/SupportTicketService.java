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

public interface SupportTicketService {
    
    // ========== TICKET CREATION & MANAGEMENT ==========

    SupportTicket createTicket(TicketType ticketType, TicketPriority priority, String subject, 
                              String description, User customer);
    
    SupportTicket createTicketByStaff(TicketType ticketType, TicketPriority priority, String subject, 
                                     String description, User customer, User createdBy);
    
    SupportTicket updateTicket(Long ticketId, String subject, String description, 
                              TicketPriority priority, User updatedBy);
    
    SupportTicket updateTicket(Long ticketId, String subject, String description, 
                              TicketPriority priority, TicketType type, User updatedBy);

    SupportTicket closeTicket(Long ticketId, String resolution, User closedBy);

    SupportTicket reopenTicket(Long ticketId, String reason, User reopenedBy);
    
    SupportTicket cancelTicket(Long ticketId, String reason, User cancelledBy);
    
    // ========== TICKET ASSIGNMENT ==========

    SupportTicket assignTicket(Long ticketId, User assignedTo, User assignedBy);

    SupportTicket reassignTicket(Long ticketId, User newAssignee, String reason, User reassignedBy);

    SupportTicket unassignTicket(Long ticketId, String reason, User unassignedBy);
    
    void autoAssignTickets();
    
    // ========== TICKET RETRIEVAL ==========

    SupportTicket getTicketById(Long ticketId);

    SupportTicket getTicketByNumber(String ticketNumber);

    Page<SupportTicket> getCustomerTickets(User customer, Pageable pageable);

    Page<SupportTicket> getAssignedTickets(User assignedTo, Pageable pageable);

    List<SupportTicket> getUnassignedTickets();

    Page<SupportTicket> getTicketsByStatus(TicketStatus status, Pageable pageable);

    Page<SupportTicket> getTicketsByPriority(TicketPriority priority, Pageable pageable);

    Page<SupportTicket> getTicketsByType(TicketType ticketType, Pageable pageable);
    
    // ========== TICKET WORKFLOW ==========

    SupportTicket updateTicketStatus(Long ticketId, TicketStatus newStatus, String comments, User updatedBy);

    SupportTicket addTicketResponse(Long ticketId, String response, User respondedBy);

    SupportTicket escalateTicket(Long ticketId, String reason, User escalatedBy);

    SupportTicket resolveTicket(Long ticketId, String resolution, User resolvedBy);
    
    // ========== TICKET SEARCH & FILTERING ==========

    List<SupportTicket> searchTickets(String keyword);

    Page<SupportTicket> filterTickets(TicketStatus status, TicketPriority priority, TicketType type, 
                                     LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    List<SupportTicket> getOverdueTickets();

    List<SupportTicket> getHighPriorityOpenTickets();
    
    // ========== TICKET ANALYTICS ==========

    Map<String, Object> getTicketStatistics();

    Map<String, Object> getResolutionTimeAnalytics();

    Map<String, Object> getStaffPerformanceMetrics(User staff);

    Map<String, Object> getCustomerSatisfactionMetrics();
    
    // ========== UTILITY METHODS ==========

    String generateTicketNumber();

    boolean canViewTicket(Long ticketId, User user);
    
    boolean canModifyTicket(Long ticketId, User user);
    
    List<User> getAvailableSupportStaff();

    Page<SupportTicket> getAllTickets(Pageable pageable);
    
    void deleteTicket(Long ticketId);
}