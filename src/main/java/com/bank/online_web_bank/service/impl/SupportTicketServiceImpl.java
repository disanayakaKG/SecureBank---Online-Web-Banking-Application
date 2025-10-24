package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.entity.SupportTicket;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.enums.TicketPriority;
import com.bank.online_web_bank.enums.TicketType;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.repository.SupportTicketRepository;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.service.SupportTicketService;
import com.bank.online_web_bank.service.AuditLogService;
import com.bank.online_web_bank.service.NotificationService;
import com.bank.online_web_bank.exception.custom.SupportTicketException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class SupportTicketServiceImpl implements SupportTicketService {
    
    @Autowired
    private SupportTicketRepository supportTicketRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private NotificationService notificationService;
    
    // Ticket response storage
    private final Map<Long, List<String>> ticketResponses = new ConcurrentHashMap<>();
    private final Map<String, Integer> ticketCounter = new ConcurrentHashMap<>();
    
    // ========== TICKET CREATION & MANAGEMENT ==========
    
    @Override
    public SupportTicket createTicket(TicketType ticketType, TicketPriority priority, String subject, 
                                     String description, User customer) {
        try {
            if (customer == null || !customer.isCustomer()) {
                throw new SupportTicketException("Only customers can create support tickets");
            }
            
            String ticketNumber = generateTicketNumber();
            LocalDateTime slaDueDate = calculateSLADueDate(priority);
            
            SupportTicket ticket = SupportTicket.builder()
                    .ticketNumber(ticketNumber)
                    .subject(subject)
                    .description(description)
                    .type(ticketType)
                    .priority(priority)
                    .status(TicketStatus.OPEN)
                    .customer(customer)
                    .createdBy(customer)
                    .slaDueDate(slaDueDate)
                    .preferredContactMethod("EMAIL")
                    .languagePreference("EN")
                    .isEscalated(false)
                    .build();
            
            SupportTicket savedTicket = supportTicketRepository.save(ticket);
            
            // Send notifications
            notificationService.notifySupportTicketCreated(customer, ticketNumber);
            
            // Log audit
            auditLogService.createAuditLog(customer, "SUPPORT_TICKET_CREATED", 
                "Support ticket created: " + ticketNumber + " - " + subject, null);
            
            log.info("Support ticket created: {} by customer: {}", ticketNumber, customer.getEmail());
            return savedTicket;
            
        } catch (Exception e) {
            log.error("Error creating support ticket: {}", e.getMessage());
            throw new SupportTicketException("Failed to create support ticket", e);
        }
    }
    
    @Override
    public SupportTicket createTicketByStaff(TicketType ticketType, TicketPriority priority, String subject, 
                                            String description, User customer, User createdBy) {
        try {
            if (!createdBy.isStaff()) {
                throw new SupportTicketException("Only staff can create tickets on behalf of customers");
            }
            
            String ticketNumber = generateTicketNumber();
            LocalDateTime slaDueDate = calculateSLADueDate(priority);
            
            SupportTicket ticket = SupportTicket.builder()
                    .ticketNumber(ticketNumber)
                    .subject(subject)
                    .description(description)
                    .type(ticketType)
                    .priority(priority)
                    .status(TicketStatus.OPEN)
                    .customer(customer)
                    .createdBy(createdBy)
                    .slaDueDate(slaDueDate)
                    .isEscalated(false)
                    .build();
            
            SupportTicket savedTicket = supportTicketRepository.save(ticket);
            
            // Log audit
            auditLogService.createAuditLog(createdBy, "SUPPORT_TICKET_CREATED_BY_STAFF", 
                "Support ticket created by staff: " + ticketNumber + " for customer: " + customer.getEmail(), null);
            
            return savedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to create support ticket by staff", e);
        }
    }
    
    @Override
    public SupportTicket updateTicket(Long ticketId, String subject, String description, 
                                     TicketPriority priority, User updatedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            if (!canModifyTicket(ticketId, updatedBy)) {
                throw new SupportTicketException("No permission to update this ticket");
            }
            
            if (subject != null) ticket.setSubject(subject);
            if (description != null) ticket.setDescription(description);
            if (priority != null) {
                ticket.setPriority(priority);
                ticket.setSlaDueDate(calculateSLADueDate(priority));
            }
            
            SupportTicket updatedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(updatedBy, "SUPPORT_TICKET_UPDATED", 
                "Support ticket updated: " + ticket.getTicketNumber(), null);
            
            return updatedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to update support ticket", e);
        }
    }
    
    // Overload method to support updating ticket type as well
    public SupportTicket updateTicket(Long ticketId, String subject, String description, 
                                     TicketPriority priority, TicketType type, User updatedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            if (!canModifyTicket(ticketId, updatedBy)) {
                throw new SupportTicketException("No permission to update this ticket");
            }
            
            if (subject != null) ticket.setSubject(subject);
            if (description != null) ticket.setDescription(description);
            if (priority != null) {
                ticket.setPriority(priority);
                ticket.setSlaDueDate(calculateSLADueDate(priority));
            }
            if (type != null) ticket.setType(type);
            
            SupportTicket updatedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(updatedBy, "SUPPORT_TICKET_UPDATED", 
                "Support ticket updated: " + ticket.getTicketNumber(), null);
            
            return updatedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to update support ticket", e);
        }
    }
    
    @Override
    public SupportTicket closeTicket(Long ticketId, String resolution, User closedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            if (!closedBy.isStaff() && !ticket.getCustomer().getUserId().equals(closedBy.getUserId())) {
                throw new SupportTicketException("No permission to close this ticket");
            }
            
            ticket.setStatus(TicketStatus.CLOSED);
            ticket.setResolution(resolution);
            ticket.setClosedAt(LocalDateTime.now());
            ticket.setResolvedAt(LocalDateTime.now());
            
            SupportTicket closedTicket = supportTicketRepository.save(ticket);
            
            // Send notification
            notificationService.notifySupportTicketResolution(ticket.getCustomer(), 
                ticket.getTicketNumber(), resolution);
            
            auditLogService.createAuditLog(closedBy, "SUPPORT_TICKET_CLOSED", 
                "Support ticket closed: " + ticket.getTicketNumber(), null);
            
            return closedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to close support ticket", e);
        }
    }
    
    @Override
    public SupportTicket reopenTicket(Long ticketId, String reason, User reopenedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            if (!canModifyTicket(ticketId, reopenedBy)) {
                throw new SupportTicketException("No permission to reopen this ticket");
            }
            
            if (!ticket.isClosed()) {
                throw new SupportTicketException("Only closed tickets can be reopened");
            }
            
            ticket.setStatus(TicketStatus.OPEN);
            ticket.setClosedAt(null);
            ticket.setInternalNotes(ticket.getInternalNotes() + "\nReopened: " + reason);
            
            SupportTicket reopenedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(reopenedBy, "SUPPORT_TICKET_REOPENED", 
                "Support ticket reopened: " + ticket.getTicketNumber() + " - " + reason, null);
            
            return reopenedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to reopen support ticket", e);
        }
    }
    
    @Override
    public SupportTicket cancelTicket(Long ticketId, String reason, User cancelledBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            if (!canModifyTicket(ticketId, cancelledBy)) {
                throw new SupportTicketException("No permission to cancel this ticket");
            }
            
            ticket.setStatus(TicketStatus.CLOSED);
            ticket.setResolution("Cancelled: " + reason);
            ticket.setClosedAt(LocalDateTime.now());
            
            SupportTicket cancelledTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(cancelledBy, "SUPPORT_TICKET_CANCELLED", 
                "Support ticket cancelled: " + ticket.getTicketNumber(), null);
            
            return cancelledTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to cancel support ticket", e);
        }
    }
    
    // ========== TICKET ASSIGNMENT ==========
    
    @Override
    public SupportTicket assignTicket(Long ticketId, User assignedTo, User assignedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            if (!assignedBy.isStaff()) {
                throw new SupportTicketException("Only staff can assign tickets");
            }
            
            if (!assignedTo.isStaff()) {
                throw new SupportTicketException("Tickets can only be assigned to staff members");
            }
            
            ticket.setAssignedTo(assignedTo);
            if (ticket.getStatus() == TicketStatus.OPEN) {
                ticket.setStatus(TicketStatus.IN_PROGRESS);
            }
            
            SupportTicket assignedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(assignedBy, "SUPPORT_TICKET_ASSIGNED", 
                "Ticket " + ticket.getTicketNumber() + " assigned to " + assignedTo.getEmail(), null);
            
            return assignedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to assign support ticket", e);
        }
    }
    
    @Override
    public SupportTicket reassignTicket(Long ticketId, User newAssignee, String reason, User reassignedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            User oldAssignee = ticket.getAssignedTo();
            ticket.setAssignedTo(newAssignee);
            ticket.setInternalNotes(ticket.getInternalNotes() + "\nReassigned: " + reason);
            
            SupportTicket reassignedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(reassignedBy, "SUPPORT_TICKET_REASSIGNED", 
                "Ticket " + ticket.getTicketNumber() + " reassigned from " + 
                (oldAssignee != null ? oldAssignee.getEmail() : "unassigned") + 
                " to " + newAssignee.getEmail(), null);
            
            return reassignedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to reassign support ticket", e);
        }
    }
    
    @Override
    public SupportTicket unassignTicket(Long ticketId, String reason, User unassignedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            User oldAssignee = ticket.getAssignedTo();
            ticket.setAssignedTo(null);
            ticket.setStatus(TicketStatus.OPEN);
            ticket.setInternalNotes(ticket.getInternalNotes() + "\nUnassigned: " + reason);
            
            SupportTicket unassignedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(unassignedBy, "SUPPORT_TICKET_UNASSIGNED", 
                "Ticket " + ticket.getTicketNumber() + " unassigned from " + 
                (oldAssignee != null ? oldAssignee.getEmail() : "unknown"), null);
            
            return unassignedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to unassign support ticket", e);
        }
    }
    
    @Override
    public void autoAssignTickets() {
        try {
            List<SupportTicket> unassignedTickets = getUnassignedTickets();
            List<User> availableStaff = getAvailableSupportStaff();
            
            if (availableStaff.isEmpty()) {
                log.warn("No available support staff for auto-assignment");
                return;
            }
            
            int staffIndex = 0;
            for (SupportTicket ticket : unassignedTickets) {
                User assignee = availableStaff.get(staffIndex % availableStaff.size());
                ticket.setAssignedTo(assignee);
                ticket.setStatus(TicketStatus.IN_PROGRESS);
                supportTicketRepository.save(ticket);
                
                log.info("Auto-assigned ticket {} to {}", ticket.getTicketNumber(), assignee.getEmail());
                staffIndex++;
            }
            
        } catch (Exception e) {
            log.error("Error in auto-assignment: {}", e.getMessage());
        }
    }
    
    // ========== TICKET RETRIEVAL ==========
    
    @Override
    public SupportTicket getTicketById(Long ticketId) {
        return supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new SupportTicketException("Support ticket not found with ID: " + ticketId));
    }
    
    @Override
    public SupportTicket getTicketByNumber(String ticketNumber) {
        return supportTicketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new SupportTicketException("Support ticket not found with number: " + ticketNumber));
    }
    
    @Override
    public Page<SupportTicket> getCustomerTickets(User customer, Pageable pageable) {
        return supportTicketRepository.findByCustomer(customer, pageable);
    }
    
    @Override
    public Page<SupportTicket> getAssignedTickets(User assignedTo, Pageable pageable) {
        return supportTicketRepository.findByAssignedTo(assignedTo, pageable);
    }
    
    @Override
    public List<SupportTicket> getUnassignedTickets() {
        return supportTicketRepository.findByAssignedToIsNull();
    }
    
    @Override
    public Page<SupportTicket> getTicketsByStatus(TicketStatus status, Pageable pageable) {
        return supportTicketRepository.findByStatus(status, pageable);
    }
    
    @Override
    public Page<SupportTicket> getTicketsByPriority(TicketPriority priority, Pageable pageable) {
        return supportTicketRepository.findByPriority(priority, pageable);
    }
    
    @Override
    public Page<SupportTicket> getTicketsByType(TicketType ticketType, Pageable pageable) {
        return supportTicketRepository.findByType(ticketType, pageable);
    }
    
    // ========== TICKET WORKFLOW ==========
    
    @Override
    public SupportTicket updateTicketStatus(Long ticketId, TicketStatus newStatus, String comments, User updatedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            TicketStatus oldStatus = ticket.getStatus();
            ticket.setStatus(newStatus);
            
            if (comments != null) {
                ticket.setInternalNotes(ticket.getInternalNotes() + "\nStatus changed: " + comments);
            }
            
            // Update response time on first status change to IN_PROGRESS
            if (oldStatus == TicketStatus.OPEN && newStatus == TicketStatus.IN_PROGRESS) {
                ticket.recordFirstResponse();
            }
            
            SupportTicket updatedTicket = supportTicketRepository.save(ticket);
            
            // Send notification on status change
            notificationService.notifySupportTicketUpdate(ticket.getCustomer(), 
                ticket.getTicketNumber(), newStatus.getDisplayName());
            
            auditLogService.createAuditLog(updatedBy, "SUPPORT_TICKET_STATUS_CHANGED", 
                "Ticket " + ticket.getTicketNumber() + " status changed from " + 
                oldStatus + " to " + newStatus, null);
            
            return updatedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to update ticket status", e);
        }
    }
    
    @Override
    public SupportTicket addTicketResponse(Long ticketId, String response, User respondedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            // Store response
            ticketResponses.computeIfAbsent(ticketId, k -> new ArrayList<>())
                          .add(respondedBy.getFullName() + ": " + response);
            
            // Update internal notes - handle null case properly
            String currentNotes = ticket.getInternalNotes();
            String newResponse = "\nResponse by " + respondedBy.getFullName() + ": " + response;
            
            if (currentNotes == null || currentNotes.trim().isEmpty()) {
                ticket.setInternalNotes(newResponse.substring(1)); // Remove leading newline for first response
            } else {
                ticket.setInternalNotes(currentNotes + newResponse);
            }
            
            // Record first response if this is from staff
            if (respondedBy.isStaff() && ticket.getFirstResponseAt() == null) {
                ticket.recordFirstResponse();
            }
            
            SupportTicket updatedTicket = supportTicketRepository.save(ticket);
            
            auditLogService.createAuditLog(respondedBy, "SUPPORT_TICKET_RESPONSE_ADDED", 
                "Response added to ticket: " + ticket.getTicketNumber(), null);
            
            return updatedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to add ticket response", e);
        }
    }
    
    @Override
    public SupportTicket escalateTicket(Long ticketId, String reason, User escalatedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            List<User> managers = getAvailableManagers();
            if (managers.isEmpty()) {
                throw new SupportTicketException("No managers available for escalation");
            }
            
            User manager = managers.get(0); // Simple assignment to first available manager
            ticket.escalate(manager);
            ticket.setInternalNotes(ticket.getInternalNotes() + "\nEscalated: " + reason);
            
            SupportTicket escalatedTicket = supportTicketRepository.save(ticket);
            
            // Send escalation notification
            notificationService.notifySupportTicketEscalation(ticket.getCustomer(), ticket.getTicketNumber());
            
            auditLogService.createAuditLog(escalatedBy, "SUPPORT_TICKET_ESCALATED", 
                "Ticket " + ticket.getTicketNumber() + " escalated to " + manager.getEmail(), null);
            
            return escalatedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to escalate support ticket", e);
        }
    }
    
    @Override
    public SupportTicket resolveTicket(Long ticketId, String resolution, User resolvedBy) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            ticket.markAsResolved(resolution, resolvedBy);
            
            SupportTicket resolvedTicket = supportTicketRepository.save(ticket);
            
            // Send resolution notification
            notificationService.notifySupportTicketResolution(ticket.getCustomer(), 
                ticket.getTicketNumber(), resolution);
            
            auditLogService.createAuditLog(resolvedBy, "SUPPORT_TICKET_RESOLVED", 
                "Ticket " + ticket.getTicketNumber() + " resolved", null);
            
            return resolvedTicket;
            
        } catch (Exception e) {
            throw new SupportTicketException("Failed to resolve support ticket", e);
        }
    }
    
    // ========== TICKET SEARCH & FILTERING ==========
    
    @Override
    public List<SupportTicket> searchTickets(String keyword) {
        try {
            // Search tickets by keyword
            return supportTicketRepository.findAll().stream()
                    .filter(ticket -> 
                        ticket.getSubject().toLowerCase().contains(keyword.toLowerCase()) ||
                        ticket.getDescription().toLowerCase().contains(keyword.toLowerCase()) ||
                        ticket.getTicketNumber().toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Error searching tickets: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public Page<SupportTicket> filterTickets(TicketStatus status, TicketPriority priority, TicketType type, 
                                            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        // Simplified filtering - would use Criteria API in production
        if (status != null) {
            return supportTicketRepository.findByStatus(status, pageable);
        } else if (priority != null) {
            return supportTicketRepository.findByPriority(priority, pageable);
        } else if (type != null) {
            return supportTicketRepository.findByType(type, pageable);
        } else {
            return supportTicketRepository.findAll(pageable);
        }
    }
    
    @Override
    public List<SupportTicket> getOverdueTickets() {
        try {
            List<TicketStatus> activeStatuses = Arrays.asList(
                TicketStatus.OPEN, TicketStatus.IN_PROGRESS, TicketStatus.ESCALATED);
            return supportTicketRepository.findOverdueTickets(LocalDateTime.now(), activeStatuses);
        } catch (Exception e) {
            log.error("Error getting overdue tickets: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<SupportTicket> getHighPriorityOpenTickets() {
        try {
            List<TicketPriority> highPriorities = Arrays.asList(
                TicketPriority.HIGH, TicketPriority.CRITICAL, TicketPriority.URGENT);
            List<TicketStatus> openStatuses = Arrays.asList(
                TicketStatus.OPEN, TicketStatus.IN_PROGRESS);
            return supportTicketRepository.findByPriorityInAndStatusInOrderByCreatedAtAsc(
                highPriorities, openStatuses);
        } catch (Exception e) {
            log.error("Error getting high priority tickets: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== TICKET ANALYTICS ==========
    
    @Override
    public Map<String, Object> getTicketStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            long totalTickets = supportTicketRepository.count();
            long openTickets = supportTicketRepository.countByStatus(TicketStatus.OPEN);
            long inProgressTickets = supportTicketRepository.countByStatus(TicketStatus.IN_PROGRESS);
            long resolvedTickets = supportTicketRepository.countByStatus(TicketStatus.RESOLVED);
            long closedTickets = supportTicketRepository.countByStatus(TicketStatus.CLOSED);
            
            stats.put("totalTickets", totalTickets);
            stats.put("openTickets", openTickets);
            stats.put("inProgressTickets", inProgressTickets);
            stats.put("resolvedTickets", resolvedTickets);
            stats.put("closedTickets", closedTickets);
            stats.put("overdueTickets", getOverdueTickets().size());
            
            return stats;
            
        } catch (Exception e) {
            log.error("Error generating ticket statistics: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    public Map<String, Object> getResolutionTimeAnalytics() {
        try {
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            LocalDateTime now = LocalDateTime.now();
            
            Double avgResolutionTime = supportTicketRepository.getAverageResolutionTimeInHours(thirtyDaysAgo, now);
            Double avgResponseTime = supportTicketRepository.getAverageResponseTimeInHours(thirtyDaysAgo, now);
            
            Map<String, Object> analytics = new HashMap<>();
            analytics.put("averageResolutionTimeHours", avgResolutionTime != null ? avgResolutionTime : 0.0);
            analytics.put("averageResponseTimeHours", avgResponseTime != null ? avgResponseTime : 0.0);
            analytics.put("reportPeriod", "Last 30 days");
            
            return analytics;
            
        } catch (Exception e) {
            log.error("Error generating resolution time analytics: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    public Map<String, Object> getStaffPerformanceMetrics(User staff) {
        try {
            List<TicketStatus> resolvedStatuses = Arrays.asList(TicketStatus.RESOLVED, TicketStatus.CLOSED);
            
            long assignedTickets = supportTicketRepository.countByAssignedToAndStatusIn(
                staff, Arrays.asList(TicketStatus.values()));
            long resolvedTickets = supportTicketRepository.countByAssignedToAndStatusIn(staff, resolvedStatuses);
            
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("staffName", staff.getFullName());
            metrics.put("assignedTickets", assignedTickets);
            metrics.put("resolvedTickets", resolvedTickets);
            metrics.put("resolutionRate", assignedTickets > 0 ? (resolvedTickets * 100.0 / assignedTickets) : 0.0);
            
            return metrics;
            
        } catch (Exception e) {
            log.error("Error generating staff performance metrics: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    public Map<String, Object> getCustomerSatisfactionMetrics() {
        try {
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            LocalDateTime now = LocalDateTime.now();
            
            Double avgSatisfaction = supportTicketRepository.getAverageSatisfactionRating(thirtyDaysAgo, now);
            Long satisfiedCustomers = supportTicketRepository.countTicketsWithMinRating(4, thirtyDaysAgo, now);
            
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("averageSatisfactionRating", avgSatisfaction != null ? avgSatisfaction : 0.0);
            metrics.put("satisfiedCustomers", satisfiedCustomers);
            metrics.put("reportPeriod", "Last 30 days");
            
            return metrics;
            
        } catch (Exception e) {
            log.error("Error generating customer satisfaction metrics: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    @Override
    public String generateTicketNumber() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        int counter = ticketCounter.compute(year, (k, v) -> v == null ? 1 : v + 1);
        return "TKT" + year + String.format("%06d", counter);
    }
    
    @Override
    public boolean canViewTicket(Long ticketId, User user) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            // Customer can view their own tickets
            if (user.isCustomer() && ticket.getCustomer().getUserId().equals(user.getUserId())) {
                return true;
            }
            
            // Staff can view tickets assigned to them or all tickets if they have management rights
            if (user.isStaff()) {
                return ticket.getAssignedTo() == null || 
                       ticket.getAssignedTo().getUserId().equals(user.getUserId()) ||
                       user.canManageStaff();
            }
            
            return false;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public boolean canModifyTicket(Long ticketId, User user) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            // Customer can modify their own open tickets
            if (user.isCustomer()) {
                return ticket.getCustomer().getUserId().equals(user.getUserId()) && 
                       ticket.getStatus() == TicketStatus.OPEN;
            }
            
            // Staff can modify tickets assigned to them or all tickets if they have management rights
            if (user.isStaff()) {
                return ticket.getAssignedTo() == null || 
                       ticket.getAssignedTo().getUserId().equals(user.getUserId()) ||
                       user.canManageStaff();
            }
            
            return false;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public List<User> getAvailableSupportStaff() {
        try {
            return userRepository.findByRole(UserRole.CUSTOMER_SUPPORT)
                    .stream()
                    .filter(User::isActive)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting available support staff: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private LocalDateTime calculateSLADueDate(TicketPriority priority) {
        int hours = priority.getResponseTimeHours();
        return LocalDateTime.now().plusHours(hours);
    }
    
    private List<User> getAvailableManagers() {
        try {
            return userRepository.findByRole(UserRole.BANK_MANAGER)
                    .stream()
                    .filter(User::isActive)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting available managers: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Page<SupportTicket> getAllTickets(Pageable pageable) {
        try {
            return supportTicketRepository.findAll(pageable);
        } catch (Exception e) {
            log.error("Error retrieving all tickets: {}", e.getMessage());
            throw new SupportTicketException("Failed to retrieve support tickets", e);
        }
    }
    
    @Override
    @Transactional
    public void deleteTicket(Long ticketId) {
        try {
            SupportTicket ticket = getTicketById(ticketId);
            
            log.info("Deleting support ticket: {} (ID: {})", ticket.getTicketNumber(), ticketId);
            
            // Delete the ticket
            supportTicketRepository.delete(ticket);
            
            log.info("Support ticket deleted successfully: {}", ticket.getTicketNumber());
            
        } catch (Exception e) {
            log.error("Error deleting ticket {}: {}", ticketId, e.getMessage());
            throw new SupportTicketException("Failed to delete support ticket", e);
        }
    }
}
