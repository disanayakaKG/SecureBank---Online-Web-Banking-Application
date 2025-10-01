package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {
    
    // ========== FINANCIAL REPORTS ==========

    Map<String, Object> generateProfitAndLossReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateBalanceSheetReport(LocalDate asOfDate);

    Map<String, Object> generateCashFlowStatement(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateIncomeStatement(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateTrialBalanceReport(LocalDate asOfDate);
    
    // ========== TRANSACTION REPORTS ==========

    Map<String, Object> generateDailyTransactionSummary(LocalDate date);

    Map<String, Object> generateTransactionVolumeReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateTransactionAnalysisReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateFailedTransactionReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateHighValueTransactionReport(LocalDate startDate, LocalDate endDate, 
                                                           java.math.BigDecimal threshold);
    
    // ========== ACCOUNT REPORTS ==========

    Map<String, Object> generateAccountSummaryReport();

    Map<String, Object> generateAccountGrowthReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateDormantAccountsReport(int inactiveDays);

    Map<String, Object> generateLowBalanceAccountsReport(java.math.BigDecimal threshold);

    Map<String, Object> generateAccountClosureReport(LocalDate startDate, LocalDate endDate);
    
    // ========== LOAN REPORTS ==========

    Map<String, Object> generateLoanPortfolioReport();

    Map<String, Object> generateLoanDisbursementReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateLoanCollectionReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateOverdueLoansReport();

    Map<String, Object> generateLoanDefaultAnalysis(LocalDate startDate, LocalDate endDate);
 
    Map<String, Object> generateEMIScheduleReport(Long loanId);
    
    // ========== CUSTOMER REPORTS ==========
    
    Map<String, Object> generateCustomerDemographicsReport();

    Map<String, Object> generateNewCustomerReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateCustomerActivityReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateCustomerProfitabilityReport();

    Map<String, Object> generateCustomerRetentionReport(LocalDate startDate, LocalDate endDate);
    
    // ========== REGULATORY REPORTS ==========
    
    Map<String, Object> generateAMLComplianceReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateSuspiciousTransactionReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateKYCComplianceReport();

    Map<String, Object> generateRegulatoryFilingReport(String reportType, LocalDate asOfDate);

    Map<String, Object> generateAuditTrailReport(LocalDate startDate, LocalDate endDate);
    
    // ========== RISK MANAGEMENT REPORTS ==========

    Map<String, Object> generateCreditRiskAssessment();

    Map<String, Object> generateOperationalRiskReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateMarketRiskAnalysis();

    Map<String, Object> generateLiquidityRiskReport();

    Map<String, Object> generateFraudDetectionReport(LocalDate startDate, LocalDate endDate);
    
    // ========== PERFORMANCE REPORTS ==========

    Map<String, Object> generateBranchPerformanceReport(String branchCode, LocalDate startDate, LocalDate endDate);
    
    Map<String, Object> generateStaffPerformanceReport(UserRole role, LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateProductPerformanceReport(LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateChannelPerformanceReport(LocalDate startDate, LocalDate endDate);
    
    // ========== ANALYTICAL REPORTS ==========

    Map<String, Object> generateTrendAnalysisReport(String metric, LocalDate startDate, LocalDate endDate);

    Map<String, Object> generateSeasonalityAnalysis(String businessArea, int years);

    Map<String, Object> generateComparativeAnalysis(LocalDate period1Start, LocalDate period1End,
                                                    LocalDate period2Start, LocalDate period2End);

    Map<String, Object> generateCorrelationAnalysis(List<String> metrics, LocalDate startDate, LocalDate endDate);
    
    // ========== DASHBOARD REPORTS ==========
    
    Map<String, Object> generateExecutiveDashboard();

    Map<String, Object> generateOperationalDashboard();

    Map<String, Object> generateBranchManagerDashboard(String branchCode);

    Map<String, Object> generateLoanOfficerDashboard(Long loanOfficerId);
    
    // ========== CUSTOM REPORTS ==========

    void createCustomReportTemplate(String templateName, String description, Map<String, Object> configuration, 
                                   User createdBy);

    Map<String, Object> generateCustomReport(String templateName, Map<String, Object> parameters);

    void updateCustomReportTemplate(String templateName, Map<String, Object> configuration, User updatedBy);

    void deleteCustomReportTemplate(String templateName, User deletedBy);

    List<Map<String, Object>> getCustomReportTemplates();
    
    // ========== SCHEDULED REPORTS ==========

    void scheduleRecurringReport(String reportType, String frequency, Map<String, Object> parameters, 
                               List<String> recipients, User scheduledBy);
    
    void updateScheduledReport(Long scheduleId, Map<String, Object> parameters, User updatedBy);

    void cancelScheduledReport(Long scheduleId, User cancelledBy);

    void generateScheduledReports();

    List<Map<String, Object>> getScheduledReports();
    
    // ========== REPORT EXPORT ==========

    byte[] exportReportToPDF(Map<String, Object> reportData, String reportTitle);

    byte[] exportReportToExcel(Map<String, Object> reportData, String reportTitle);

    byte[] exportReportToCSV(Map<String, Object> reportData);
    
    String exportReportToJSON(Map<String, Object> reportData);
    
    // ========== REPORT SHARING ==========
    
    void shareReportViaEmail(Map<String, Object> reportData, String format, List<String> recipients, 
                           String subject, User sharedBy);

    String generateShareableReportURL(Map<String, Object> reportData, int validityDays, User generatedBy);
    

    void sendReportToExternalSystem(Map<String, Object> reportData, String systemEndpoint, 
                                   Map<String, String> headers);
    
    // ========== REPORT HISTORY & AUDIT ==========

    List<Map<String, Object>> getReportHistory(String reportType, int limit);
    

    List<Map<String, Object>> getReportAccessLog(String reportId);

    void archiveOldReports(int retentionDays);

    void deleteExpiredReports();
    
    // ========== REPORT VALIDATION ==========
    
    boolean validateReportParameters(String reportType, Map<String, Object> parameters);

    boolean validateReportDataIntegrity(Map<String, Object> reportData);

    Map<String, Object> getReportParameterSchema(String reportType);
    
    // ========== REPORT ANALYTICS ==========

    Map<String, Object> getReportUsageStatistics();
    
    List<Map<String, Object>> getMostRequestedReports(int limit);

    Map<String, Object> getReportPerformanceMetrics();
 
    Map<String, Object> getUserReportPreferences(User user);
    
    // ========== UTILITY METHODS ==========

    boolean canAccessReport(String reportType, User user);

    List<String> getAvailableReportsForUser(User user);
    
    Map<String, Object> formatReportData(Map<String, Object> rawData, String format);
    
    long getReportExecutionTime(String reportType, Map<String, Object> parameters);
}