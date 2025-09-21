package com.bank.online_web_bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.bank.online_web_bank.entity.SystemConfig;
import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.enums.ConfigStatus;
import com.bank.online_web_bank.enums.ConfigType;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long> {
    
    // Basic configuration queries
    Optional<SystemConfig> findByConfigKey(String configKey);
    
    Optional<SystemConfig> findByConfigKeyAndStatus(String configKey, ConfigStatus status);
    
    List<SystemConfig> findByStatus(ConfigStatus status);
    
    List<SystemConfig> findByConfigType(ConfigType configType);
    
    List<SystemConfig> findByCategory(ConfigCategory category);
    
    // Active configuration queries
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.status = 'ACTIVE' ORDER BY sc.category, sc.configKey")
    List<SystemConfig> findAllActiveConfigs();
    
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.configType = :configType AND sc.status = 'ACTIVE'")
    List<SystemConfig> findActiveConfigsByType(@Param("configType") ConfigType configType);
    
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.category = :category AND sc.status = 'ACTIVE'")
    List<SystemConfig> findActiveConfigsByCategory(@Param("category") ConfigCategory category);
    
    // Pending approval queries
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.status = 'PENDING' ORDER BY sc.createdAt ASC")
    List<SystemConfig> findPendingConfigs();
    
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.category = :category AND sc.status = 'PENDING' ORDER BY sc.createdAt ASC")
    List<SystemConfig> findPendingConfigsByCategory(@Param("category") ConfigCategory category);
    
    // Banking-specific queries
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.configKey LIKE '%INTEREST_RATE' AND sc.status = 'ACTIVE'")
    List<SystemConfig> findAllInterestRates();
    
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.configKey LIKE '%LIMIT' AND sc.status = 'ACTIVE'")
    List<SystemConfig> findAllTransactionLimits();
    
    // Configuration existence check
    boolean existsByConfigKey(String configKey);
    
    boolean existsByConfigKeyAndStatus(String configKey, ConfigStatus status);
    
    // Audit and history
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.configKey = :configKey ORDER BY sc.createdAt DESC")
    List<SystemConfig> findConfigHistory(@Param("configKey") String configKey);
    
    @Query("SELECT sc FROM SystemConfig sc WHERE sc.updatedBy = :userId ORDER BY sc.updatedAt DESC")
    List<SystemConfig> findConfigsByUpdatedBy(@Param("userId") Long userId);
}