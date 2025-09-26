package com.bank.online_web_bank.exception.custom;

/**
 * ReportGenerationException - Custom exception for report generation operations
 * University Level Implementation for Sri Lankan banking system
 */
public class ReportGenerationException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Report generation failed";
    
    public ReportGenerationException() {
        super(DEFAULT_MESSAGE);
    }
    
    public ReportGenerationException(String message) {
        super(message);
    }
    
    public ReportGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ReportGenerationException(String reportType, boolean isReportType) {
        super("Failed to generate report of type: " + reportType);
    }
    
    public ReportGenerationException(String reportType, String reason) {
        super("Failed to generate " + reportType + " report: " + reason);
    }
}
