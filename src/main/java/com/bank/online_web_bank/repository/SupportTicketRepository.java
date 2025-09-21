package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.SupportTicket;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.enums.TicketPriority;
import com.bank.online_web_bank.enums.TicketType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * SupportTicketRepository - For managing customer support tickets
 * Following your existing repository pattern
 */
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {
    
    // Basic finder methods
    Optional<SupportTicket> findByTicketNumber(String ticketNumber);
    
    // Customer-related queries
    Page<SupportTicket> findByCustomer(User customer, Pageable pageable);
    Page<SupportTicket> findByCustomerAndStatus(User customer, TicketStatus status, Pageable pageable);
    List<SupportTicket> findByCustomerOrderByCreatedAtDesc(User customer);
    
    // Staff assignment queries
    Page<SupportTicket> findByAssignedTo(User assignedTo, Pageable pageable);
    Page<SupportTicket> findByAssignedToAndStatus(User assignedTo, TicketStatus status, Pageable pageable);
    List<SupportTicket> findByAssignedToIsNull();
    
    // Status-based queries
    Page<SupportTicket> findByStatus(TicketStatus status, Pageable pageable);
    Page<SupportTicket> findByStatusIn(List<TicketStatus> statuses, Pageable pageable);
    List<SupportTicket> findByStatusOrderByPriorityDescCreatedAtAsc(TicketStatus status);
    
    // Priority-based queries
    Page<SupportTicket> findByPriority(TicketPriority priority, Pageable pageable);
    List<SupportTicket> findByPriorityInAndStatusInOrderByCreatedAtAsc(
        List<TicketPriority> priorities, List<TicketStatus> statuses);
    
    // Type-based queries
    Page<SupportTicket> findByType(TicketType type, Pageable pageable);
    Page<SupportTicket> findByTypeAndStatus(TicketType type, TicketStatus status, Pageable pageable);
    
    // Escalation queries
    List<SupportTicket> findByIsEscalatedTrue();
    Page<SupportTicket> findByEscalatedTo(User escalatedTo, Pageable pageable);
    
    // Date range queries
    @Query("SELECT st FROM SupportTicket st WHERE st.createdAt BETWEEN :startDate AND :endDate")
    Page<SupportTicket> findByCreatedAtBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable);
    
    @Query("SELECT st FROM SupportTicket st WHERE st.resolvedAt BETWEEN :startDate AND :endDate")
    List<SupportTicket> findByResolvedAtBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
    
    // SLA and overdue tickets
    @Query("SELECT st FROM SupportTicket st WHERE st.slaDueDate < :currentTime AND st.status IN :activeStatuses")
    List<SupportTicket> findOverdueTickets(
        @Param("currentTime") LocalDateTime currentTime,
        @Param("activeStatuses") List<TicketStatus> activeStatuses);
    
    @Query("SELECT st FROM SupportTicket st WHERE st.slaDueDate BETWEEN :startTime AND :endTime AND st.status IN :activeStatuses")
    List<SupportTicket> findTicketsDueSoon(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("activeStatuses") List<TicketStatus> activeStatuses);
    
    // Analytics and reporting queries
    @Query("SELECT COUNT(st) FROM SupportTicket st WHERE st.status = :status")
    Long countByStatus(@Param("status") TicketStatus status);
    
    @Query("SELECT COUNT(st) FROM SupportTicket st WHERE st.assignedTo = :user AND st.status IN :statuses")
    Long countByAssignedToAndStatusIn(@Param("user") User user, @Param("statuses") List<TicketStatus> statuses);
    
    @Query("SELECT COUNT(st) FROM SupportTicket st WHERE st.customer = :customer AND st.status IN :statuses")
    Long countByCustomerAndStatusIn(@Param("customer") User customer, @Param("statuses") List<TicketStatus> statuses);
    
    @Query("SELECT st.type, COUNT(st) FROM SupportTicket st WHERE st.createdAt BETWEEN :startDate AND :endDate GROUP BY st.type")
    List<Object[]> getTicketCountByType(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT st.priority, COUNT(st) FROM SupportTicket st WHERE st.createdAt BETWEEN :startDate AND :endDate GROUP BY st.priority")
    List<Object[]> getTicketCountByPriority(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
    
    // Performance metrics
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, st.createdAt, st.resolvedAt)) FROM SupportTicket st WHERE st.resolvedAt IS NOT NULL AND st.createdAt BETWEEN :startDate AND :endDate")
    Double getAverageResolutionTimeInHours(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, st.createdAt, st.firstResponseAt)) FROM SupportTicket st WHERE st.firstResponseAt IS NOT NULL AND st.createdAt BETWEEN :startDate AND :endDate")
    Double getAverageResponseTimeInHours(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
    
    // Complex search queries
    @Query("SELECT st FROM SupportTicket st WHERE " +
           "(:customerId IS NULL OR st.customer.id = :customerId) AND " +
           "(:assignedToId IS NULL OR st.assignedTo.id = :assignedToId) AND " +
           "(:status IS NULL OR st.status = :status) AND " +
           "(:priority IS NULL OR st.priority = :priority) AND " +
           "(:type IS NULL OR st.type = :type) AND " +
           "(:isEscalated IS NULL OR st.isEscalated = :isEscalated) AND " +
           "(:startDate IS NULL OR st.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR st.createdAt <= :endDate) AND " +
           "(:searchTerm IS NULL OR LOWER(st.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           " LOWER(st.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<SupportTicket> findTicketsWithFilters(
        @Param("customerId") Long customerId,
        @Param("assignedToId") Long assignedToId,
        @Param("status") TicketStatus status,
        @Param("priority") TicketPriority priority,
        @Param("type") TicketType type,
        @Param("isEscalated") Boolean isEscalated,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("searchTerm") String searchTerm,
        Pageable pageable);
    
    // Unassigned tickets for assignment
    @Query("SELECT st FROM SupportTicket st WHERE st.assignedTo IS NULL AND st.status IN :statuses ORDER BY st.priority DESC, st.createdAt ASC")
    List<SupportTicket> findUnassignedTicketsByPriority(@Param("statuses") List<TicketStatus> statuses);
    
    // Customer satisfaction queries
    @Query("SELECT AVG(st.satisfactionRating) FROM SupportTicket st WHERE st.satisfactionRating IS NOT NULL AND st.resolvedAt BETWEEN :startDate AND :endDate")
    Double getAverageSatisfactionRating(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(st) FROM SupportTicket st WHERE st.satisfactionRating >= :minRating AND st.resolvedAt BETWEEN :startDate AND :endDate")
    Long countTicketsWithMinRating(
        @Param("minRating") Integer minRating,
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);
}
