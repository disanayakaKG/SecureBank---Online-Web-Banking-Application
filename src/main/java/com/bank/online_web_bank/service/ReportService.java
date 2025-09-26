package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {
    
    // ========== FINANCIAL REPORTS ==========
    
    /**
     * Generate profit and loss report
     */
    Map<String, Object> generateProfitAndLossReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate balance sheet report
     */
    Map<String, Object> generateBalanceSheetReport(LocalDate asOfDate);
    
    /**
     * Generate cash flow statement
     */
    Map<String, Object> generateCashFlowStatement(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate income statement
     */
    Map<String, Object> generateIncomeStatement(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate trial balance report
     */
    Map<String, Object> generateTrialBalanceReport(LocalDate asOfDate);
    
    // ========== TRANSACTION REPORTS ==========
    
    /**
     * Generate daily transaction summary
     */
    Map<String, Object> generateDailyTransactionSummary(LocalDate date);
    
    /**
     * Generate transaction volume report
     */
    Map<String, Object> generateTransactionVolumeReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate transaction analysis report
     */
    Map<String, Object> generateTransactionAnalysisReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate failed transaction report
     */
    Map<String, Object> generateFailedTransactionReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate high value transaction report
     */
    Map<String, Object> generateHighValueTransactionReport(LocalDate startDate, LocalDate endDate, 
                                                           java.math.BigDecimal threshold);
    
    // ========== ACCOUNT REPORTS ==========
    
    /**
     * Generate account summary report
     */
    Map<String, Object> generateAccountSummaryReport();
    
    /**
     * Generate account growth report
     */
    Map<String, Object> generateAccountGrowthReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate dormant accounts report
     */
    Map<String, Object> generateDormantAccountsReport(int inactiveDays);
    
    /**
     * Generate low balance accounts report
     */
    Map<String, Object> generateLowBalanceAccountsReport(java.math.BigDecimal threshold);
    
    /**
     * Generate account closure report
     */
    Map<String, Object> generateAccountClosureReport(LocalDate startDate, LocalDate endDate);
    
    // ========== LOAN REPORTS ==========
    
    /**
     * Generate loan portfolio report
     */
    Map<String, Object> generateLoanPortfolioReport();
    
    /**
     * Generate loan disbursement report
     */
    Map<String, Object> generateLoanDisbursementReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate loan collection report
     */
    Map<String, Object> generateLoanCollectionReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate overdue loans report
     */
    Map<String, Object> generateOverdueLoansReport();
    
    /**
     * Generate loan default analysis
     */
    Map<String, Object> generateLoanDefaultAnalysis(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate EMI schedule report
     */
    Map<String, Object> generateEMIScheduleReport(Long loanId);
    
    // ========== CUSTOMER REPORTS ==========
    
    /**
     * Generate customer demographics report
     */
    Map<String, Object> generateCustomerDemographicsReport();
    
    /**
     * Generate new customer acquisition report
     */
    Map<String, Object> generateNewCustomerReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate customer activity report
     */
    Map<String, Object> generateCustomerActivityReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate customer profitability report
     */
    Map<String, Object> generateCustomerProfitabilityReport();
    
    /**
     * Generate customer retention report
     */
    Map<String, Object> generateCustomerRetentionReport(LocalDate startDate, LocalDate endDate);
    
    // ========== REGULATORY REPORTS ==========
    
    /**
     * Generate AML compliance report
     */
    Map<String, Object> generateAMLComplianceReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate suspicious transaction report
     */
    Map<String, Object> generateSuspiciousTransactionReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate KYC compliance report
     */
    Map<String, Object> generateKYCComplianceReport();
    
    /**
     * Generate regulatory filing report
     */
    Map<String, Object> generateRegulatoryFilingReport(String reportType, LocalDate asOfDate);
    
    /**
     * Generate audit trail report
     */
    Map<String, Object> generateAuditTrailReport(LocalDate startDate, LocalDate endDate);
    
    // ========== RISK MANAGEMENT REPORTS ==========
    
    /**
     * Generate credit risk assessment
     */
    Map<String, Object> generateCreditRiskAssessment();
    
    /**
     * Generate operational risk report
     */
    Map<String, Object> generateOperationalRiskReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate market risk analysis
     */
    Map<String, Object> generateMarketRiskAnalysis();
    
    /**
     * Generate liquidity risk report
     */
    Map<String, Object> generateLiquidityRiskReport();
    
    /**
     * Generate fraud detection report
     */
    Map<String, Object> generateFraudDetectionReport(LocalDate startDate, LocalDate endDate);
    
    // ========== PERFORMANCE REPORTS ==========
    
    /**
     * Generate branch performance report
     */
    Map<String, Object> generateBranchPerformanceReport(String branchCode, LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate staff performance report
     */
    Map<String, Object> generateStaffPerformanceReport(UserRole role, LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate product performance report
     */
    Map<String, Object> generateProductPerformanceReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate channel performance report
     */
    Map<String, Object> generateChannelPerformanceReport(LocalDate startDate, LocalDate endDate);
    
    // ========== ANALYTICAL REPORTS ==========
    
    /**
     * Generate trend analysis report
     */
    Map<String, Object> generateTrendAnalysisReport(String metric, LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate seasonality analysis
     */
    Map<String, Object> generateSeasonalityAnalysis(String businessArea, int years);
    
    /**
     * Generate comparative analysis
     */
    Map<String, Object> generateComparativeAnalysis(LocalDate period1Start, LocalDate period1End,
                                                    LocalDate period2Start, LocalDate period2End);
    
    /**
     * Generate correlation analysis
     */
    Map<String, Object> generateCorrelationAnalysis(List<String> metrics, LocalDate startDate, LocalDate endDate);
    
    // ========== DASHBOARD REPORTS ==========
    
    /**
     * Generate executive dashboard
     */
    Map<String, Object> generateExecutiveDashboard();
    
    /**
     * Generate operational dashboard
     */
    Map<String, Object> generateOperationalDashboard();
    
    /**
     * Generate branch manager dashboard
     */
    Map<String, Object> generateBranchManagerDashboard(String branchCode);
    
    /**
     * Generate loan officer dashboard
     */
    Map<String, Object> generateLoanOfficerDashboard(Long loanOfficerId);
    
    // ========== CUSTOM REPORTS ==========
    
    /**
     * Create custom report template
     */
    void createCustomReportTemplate(String templateName, String description, Map<String, Object> configuration, 
                                   User createdBy);
    
    /**
     * Generate custom report
     */
    Map<String, Object> generateCustomReport(String templateName, Map<String, Object> parameters);
    
    /**
     * Update custom report template
     */
    void updateCustomReportTemplate(String templateName, Map<String, Object> configuration, User updatedBy);
    
    /**
     * Delete custom report template
     */
    void deleteCustomReportTemplate(String templateName, User deletedBy);
    
    /**
     * Get available custom report templates
     */
    List<Map<String, Object>> getCustomReportTemplates();
    
    // ========== SCHEDULED REPORTS ==========
    
    /**
     * Schedule recurring report
     */
    void scheduleRecurringReport(String reportType, String frequency, Map<String, Object> parameters, 
                               List<String> recipients, User scheduledBy);
    
    /**
     * Update scheduled report
     */
    void updateScheduledReport(Long scheduleId, Map<String, Object> parameters, User updatedBy);
    
    /**
     * Cancel scheduled report
     */
    void cancelScheduledReport(Long scheduleId, User cancelledBy);
    
    /**
     * Generate scheduled reports
     */
    void generateScheduledReports();
    
    /**
     * Get scheduled reports
     */
    List<Map<String, Object>> getScheduledReports();
    
    // ========== REPORT EXPORT ==========
    
    /**
     * Export report to PDF
     */
    byte[] exportReportToPDF(Map<String, Object> reportData, String reportTitle);
    
    /**
     * Export report to Excel
     */
    byte[] exportReportToExcel(Map<String, Object> reportData, String reportTitle);
    
    /**
     * Export report to CSV
     */
    byte[] exportReportToCSV(Map<String, Object> reportData);
    
    /**
     * Export report to JSON
     */
    String exportReportToJSON(Map<String, Object> reportData);
    
    // ========== REPORT SHARING ==========
    
    /**
     * Share report via email
     */
    void shareReportViaEmail(Map<String, Object> reportData, String format, List<String> recipients, 
                           String subject, User sharedBy);
    
    /**
     * Generate report URL for sharing
     */
    String generateShareableReportURL(Map<String, Object> reportData, int validityDays, User generatedBy);
    
    /**
     * Send report to external system
     */
    void sendReportToExternalSystem(Map<String, Object> reportData, String systemEndpoint, 
                                   Map<String, String> headers);
    
    // ========== REPORT HISTORY & AUDIT ==========
    
    /**
     * Get report generation history
     */
    List<Map<String, Object>> getReportHistory(String reportType, int limit);
    
    /**
     * Get report access log
     */
    List<Map<String, Object>> getReportAccessLog(String reportId);
    
    /**
     * Archive old reports
     */
    void archiveOldReports(int retentionDays);
    
    /**
     * Delete expired reports
     */
    void deleteExpiredReports();
    
    // ========== REPORT VALIDATION ==========
    
    /**
     * Validate report parameters
     */
    boolean validateReportParameters(String reportType, Map<String, Object> parameters);
    
    /**
     * Validate report data integrity
     */
    boolean validateReportDataIntegrity(Map<String, Object> reportData);
    
    /**
     * Get report parameter schema
     */
    Map<String, Object> getReportParameterSchema(String reportType);
    
    // ========== REPORT ANALYTICS ==========
    
    /**
     * Get report usage statistics
     */
    Map<String, Object> getReportUsageStatistics();
    
    /**
     * Get most requested reports
     */
    List<Map<String, Object>> getMostRequestedReports(int limit);
    
    /**
     * Get report performance metrics
     */
    Map<String, Object> getReportPerformanceMetrics();
    
    /**
     * Get user report preferences
     */
    Map<String, Object> getUserReportPreferences(User user);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Check if user can access report
     */
    boolean canAccessReport(String reportType, User user);
    
    /**
     * Get available reports for user
     */
    List<String> getAvailableReportsForUser(User user);
    
    /**
     * Format report data for display
     */
    Map<String, Object> formatReportData(Map<String, Object> rawData, String format);
    
    /**
     * Calculate report execution time
     */
    long getReportExecutionTime(String reportType, Map<String, Object> parameters);
}