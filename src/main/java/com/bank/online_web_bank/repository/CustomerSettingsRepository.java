package com.bank.online_web_bank.repository;

import com.bank.online_web_bank.entity.CustomerSettings;
import com.bank.online_web_bank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerSettingsRepository extends JpaRepository<CustomerSettings, Long> {

    /**
     * Find settings by user ID
     */
    Optional<CustomerSettings> findByUser_UserId(Long userId);

    /**
     * Find settings by user
     */
    Optional<CustomerSettings> findByUser(User user);

    /**
     * Find all pending limit requests
     */
    @Query("SELECT cs FROM CustomerSettings cs WHERE cs.requestStatus = 'PENDING'")
    List<CustomerSettings> findPendingLimitRequests();

    /**
     * Find all pending limit requests ordered by request date
     */
    @Query("SELECT cs FROM CustomerSettings cs WHERE cs.requestStatus = 'PENDING' ORDER BY cs.requestDate ASC")
    List<CustomerSettings> findPendingLimitRequestsOrderByDate();
    
    /**
     * Find by request status ordered by request date
     */
    List<CustomerSettings> findByRequestStatusOrderByRequestDateAsc(CustomerSettings.RequestStatus requestStatus);
    
    /**
     * Find by request status ordered by request date descending (most recent first)
     */
    List<CustomerSettings> findByRequestStatusOrderByRequestDateDesc(CustomerSettings.RequestStatus requestStatus);

    /**
     * Check if user has active limit request
     */
    @Query("SELECT CASE WHEN COUNT(cs) > 0 THEN true ELSE false END FROM CustomerSettings cs " +
           "WHERE cs.user.userId = :userId AND cs.requestStatus = 'PENDING'")
    boolean hasActiveLimitRequest(@Param("userId") Long userId);

    /**
     * Find settings with pending requests by user ID
     */
    @Query("SELECT cs FROM CustomerSettings cs WHERE cs.user.userId = :userId AND cs.requestStatus = 'PENDING'")
    Optional<CustomerSettings> findPendingRequestByUserId(@Param("userId") Long userId);

    /**
     * Count pending requests
     */
    @Query("SELECT COUNT(cs) FROM CustomerSettings cs WHERE cs.requestStatus = 'PENDING'")
    long countPendingRequests();
    
    /**
     * Count approved requests
     */
    @Query("SELECT COUNT(cs) FROM CustomerSettings cs WHERE cs.requestStatus = 'APPROVED'")
    long countApprovedRequests();
    
    /**
     * Count rejected requests
     */
    @Query("SELECT COUNT(cs) FROM CustomerSettings cs WHERE cs.requestStatus = 'REJECTED'")
    long countRejectedRequests();

    /**
     * Find settings for users with expired requests (older than 30 days)
     */
    @Query("SELECT cs FROM CustomerSettings cs WHERE cs.requestStatus = 'PENDING' " +
           "AND cs.requestDate < DATEADD(DAY, -30, CURRENT_DATE)")
    List<CustomerSettings> findExpiredRequests();
}