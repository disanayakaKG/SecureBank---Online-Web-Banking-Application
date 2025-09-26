package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.dto.response.ReportResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ReportMapper - Simple mapper for report operations
 * University Level Implementation for Sri Lankan banking system
 */
public class ReportMapper {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Convert report data to ReportResponse
    public static ReportResponse toReportResponse(Map<String, Object> reportData) {
        if (reportData == null) {
            return null;
        }
        
        return ReportResponse.builder()
                .reportType((String) reportData.get("reportType"))
                .title(generateReportTitle(reportData))
                .data(reportData)
                .generatedAt((LocalDateTime) reportData.get("generatedAt"))
                .format("JSON")
                .size(calculateReportSize(reportData))
                .success(true)
                .build();
    }
    
    // Convert transactions to summary list for reports
    public static List<Map<String, Object>> toTransactionSummaryList(List<Transaction> transactions) {
        if (transactions == null) {
            return new ArrayList<>();
        }
        
        return transactions.stream()
                .map(ReportMapper::toTransactionSummary)
                .collect(Collectors.toList());
    }
    
    // Convert single transaction to summary map
    public static Map<String, Object> toTransactionSummary(Transaction transaction) {
        if (transaction == null) {
            return new HashMap<>();
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("transactionId", transaction.getTransactionId());
        summary.put("reference", transaction.getTransactionReference());
        summary.put("type", transaction.getTransactionType().getDisplayName());
        summary.put("amount", transaction.getAmount());
        summary.put("status", transaction.getStatus().getDisplayName());
        summary.put("date", transaction.getCreatedAt().format(DATETIME_FORMATTER));
        summary.put("description", transaction.getDescription());
        return summary;
    }
    
    // Convert users to summary list for reports
    public static List<Map<String, Object>> toUserSummaryList(List<User> users) {
        if (users == null) {
            return new ArrayList<>();
        }
        
        return users.stream()
                .map(ReportMapper::toUserSummary)
                .collect(Collectors.toList());
    }
    
    // Convert single user to summary map
    public static Map<String, Object> toUserSummary(User user) {
        if (user == null) {
            return new HashMap<>();
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("userId", user.getUserId());
        summary.put("name", user.getFullName());
        summary.put("email", user.getEmail());
        summary.put("role", user.getRole().getDisplayName());
        summary.put("status", user.getStatus().getDisplayName());
        summary.put("joinDate", user.getCreatedAt().toLocalDate().format(DATE_FORMATTER));
        return summary;
    }
    
    // Format report for PDF export
    public static String formatReportForPDF(Map<String, Object> reportData, String title) {
        StringBuilder pdf = new StringBuilder();
        pdf.append("PDF Report: ").append(title).append("\n");
        pdf.append("Generated: ").append(LocalDateTime.now().format(DATETIME_FORMATTER)).append("\n");
        pdf.append("=".repeat(50)).append("\n\n");
        
        for (Map.Entry<String, Object> entry : reportData.entrySet()) {
            pdf.append(entry.getKey()).append(": ").append(formatValue(entry.getValue())).append("\n");
        }
        
        return pdf.toString();
    }
    
    // Format report for Excel export
    public static String formatReportForExcel(Map<String, Object> reportData, String title) {
        StringBuilder excel = new StringBuilder();
        excel.append(title).append("\n");
        excel.append("Generated,").append(LocalDateTime.now().format(DATETIME_FORMATTER)).append("\n\n");
        
        // Header row
        excel.append("Field,Value\n");
        
        // Data rows
        for (Map.Entry<String, Object> entry : reportData.entrySet()) {
            excel.append(entry.getKey()).append(",").append(formatValueForCSV(entry.getValue())).append("\n");
        }
        
        return excel.toString();
    }
    
    // Format report for CSV export
    public static String formatReportForCSV(Map<String, Object> reportData) {
        StringBuilder csv = new StringBuilder();
        
        // Header row
        Set<String> keys = reportData.keySet();
        csv.append(String.join(",", keys)).append("\n");
        
        // Data row
        List<String> values = keys.stream()
                .map(key -> formatValueForCSV(reportData.get(key)))
                .collect(Collectors.toList());
        csv.append(String.join(",", values)).append("\n");
        
        return csv.toString();
    }
    
    // Format report for JSON export
    public static String formatReportForJSON(Map<String, Object> reportData) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        
        List<String> entries = new ArrayList<>();
        for (Map.Entry<String, Object> entry : reportData.entrySet()) {
            entries.add("  \"" + entry.getKey() + "\": " + formatValueForJSON(entry.getValue()));
        }
        
        json.append(String.join(",\n", entries));
        json.append("\n}");
        
        return json.toString();
    }
    
    // Create summary statistics from report data
    public static Map<String, Object> createSummaryStatistics(Map<String, Object> reportData) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("reportType", reportData.get("reportType"));
        stats.put("generatedAt", reportData.get("generatedAt"));
        stats.put("dataPoints", reportData.size());
        stats.put("hasNumericData", containsNumericData(reportData));
        stats.put("hasDateData", containsDateData(reportData));
        
        return stats;
    }
    
    // Create executive summary from detailed report
    public static Map<String, Object> createExecutiveSummary(Map<String, Object> reportData) {
        Map<String, Object> summary = new HashMap<>();
        
        String reportType = (String) reportData.get("reportType");
        summary.put("reportType", reportType);
        summary.put("title", generateExecutiveTitle(reportType));
        summary.put("keyMetrics", extractKeyMetrics(reportData));
        summary.put("insights", generateInsights(reportData));
        summary.put("recommendations", generateRecommendations(reportData));
        summary.put("generatedAt", LocalDateTime.now());
        
        return summary;
    }
    
    // Generate chart data from report
    public static Map<String, Object> generateChartData(Map<String, Object> reportData, String chartType) {
        Map<String, Object> chartData = new HashMap<>();
        
        chartData.put("chartType", chartType);
        chartData.put("labels", extractLabels(reportData));
        chartData.put("datasets", extractDatasets(reportData));
        chartData.put("options", getDefaultChartOptions(chartType));
        
        return chartData;
    }
    
    // Format monetary values for display
    public static String formatCurrency(Object value) {
        if (value == null) return "LKR 0.00";
        
        if (value instanceof Number) {
            return String.format("LKR %,.2f", ((Number) value).doubleValue());
        }
        
        return "LKR " + value.toString();
    }
    
    // Format percentage values for display
    public static String formatPercentage(Object value) {
        if (value == null) return "0%";
        
        if (value instanceof Number) {
            return String.format("%.2f%%", ((Number) value).doubleValue());
        }
        
        return value.toString();
    }
    
    // Helper method to generate report title
    private static String generateReportTitle(Map<String, Object> reportData) {
        String reportType = (String) reportData.get("reportType");
        if (reportType == null) return "Banking Report";
        
        switch (reportType) {
            case "PROFIT_AND_LOSS": return "Profit & Loss Statement";
            case "BALANCE_SHEET": return "Balance Sheet Report";
            case "CASH_FLOW": return "Cash Flow Statement";
            case "TRANSACTION_VOLUME": return "Transaction Volume Analysis";
            case "CUSTOMER_DEMOGRAPHICS": return "Customer Demographics Report";
            case "LOAN_PORTFOLIO": return "Loan Portfolio Summary";
            default: return reportType.replace("_", " ") + " Report";
        }
    }
    
    // Helper method to calculate report size
    private static Long calculateReportSize(Map<String, Object> reportData) {
        return (long) reportData.toString().length();
    }
    
    // Helper method to format values for display
    private static String formatValue(Object value) {
        if (value == null) return "N/A";
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(DATETIME_FORMATTER);
        }
        if (value instanceof java.math.BigDecimal) {
            return formatCurrency(value);
        }
        if (value instanceof Number && value.toString().contains(".")) {
            return String.format("%.2f", ((Number) value).doubleValue());
        }
        return value.toString();
    }
    
    // Helper method to format values for CSV
    private static String formatValueForCSV(Object value) {
        String formatted = formatValue(value);
        // Escape commas and quotes for CSV
        if (formatted.contains(",") || formatted.contains("\"")) {
            return "\"" + formatted.replace("\"", "\"\"") + "\"";
        }
        return formatted;
    }
    
    // Helper method to format values for JSON
    private static String formatValueForJSON(Object value) {
        if (value == null) return "null";
        if (value instanceof String || value instanceof LocalDateTime) {
            return "\"" + value.toString().replace("\"", "\\\"") + "\"";
        }
        if (value instanceof Boolean) {
            return value.toString().toLowerCase();
        }
        return value.toString();
    }
    
    // Helper method to check for numeric data
    private static boolean containsNumericData(Map<String, Object> data) {
        return data.values().stream()
                .anyMatch(value -> value instanceof Number);
    }
    
    // Helper method to check for date data
    private static boolean containsDateData(Map<String, Object> data) {
        return data.values().stream()
                .anyMatch(value -> value instanceof LocalDateTime || value instanceof java.time.LocalDate);
    }
    
    // Helper method to generate executive title
    private static String generateExecutiveTitle(String reportType) {
        return "Executive Summary - " + generateReportTitle(Map.of("reportType", reportType));
    }
    
    // Helper method to extract key metrics
    private static Map<String, Object> extractKeyMetrics(Map<String, Object> reportData) {
        Map<String, Object> metrics = new HashMap<>();
        
        // Extract key financial metrics
        if (reportData.containsKey("totalIncome")) {
            metrics.put("Total Income", formatCurrency(reportData.get("totalIncome")));
        }
        if (reportData.containsKey("totalExpenses")) {
            metrics.put("Total Expenses", formatCurrency(reportData.get("totalExpenses")));
        }
        if (reportData.containsKey("netProfit")) {
            metrics.put("Net Profit", formatCurrency(reportData.get("netProfit")));
        }
        if (reportData.containsKey("totalTransactions")) {
            metrics.put("Total Transactions", reportData.get("totalTransactions"));
        }
        if (reportData.containsKey("totalVolume")) {
            metrics.put("Total Volume", formatCurrency(reportData.get("totalVolume")));
        }
        
        return metrics;
    }
    
    // Helper method to generate insights
    private static List<String> generateInsights(Map<String, Object> reportData) {
        List<String> insights = new ArrayList<>();
        
        String reportType = (String) reportData.get("reportType");
        switch (reportType) {
            case "PROFIT_AND_LOSS":
                insights.add("Revenue performance analysis based on current period");
                insights.add("Cost optimization opportunities identified");
                break;
            case "TRANSACTION_VOLUME":
                insights.add("Peak transaction periods identified for resource allocation");
                insights.add("Channel performance trends analyzed");
                break;
            case "CUSTOMER_DEMOGRAPHICS":
                insights.add("Customer distribution patterns analyzed");
                insights.add("Growth opportunities in specific segments identified");
                break;
            default:
                insights.add("Data analysis completed successfully");
                insights.add("Key performance indicators tracked");
        }
        
        return insights;
    }
    
    // Helper method to generate recommendations
    private static List<String> generateRecommendations(Map<String, Object> reportData) {
        List<String> recommendations = new ArrayList<>();
        
        String reportType = (String) reportData.get("reportType");
        switch (reportType) {
            case "PROFIT_AND_LOSS":
                recommendations.add("Monitor expense ratios and optimize operational costs");
                recommendations.add("Focus on high-margin revenue streams");
                break;
            case "TRANSACTION_VOLUME":
                recommendations.add("Enhance digital channels during peak hours");
                recommendations.add("Implement load balancing for better performance");
                break;
            case "CUSTOMER_DEMOGRAPHICS":
                recommendations.add("Develop targeted products for growing segments");
                recommendations.add("Improve customer retention strategies");
                break;
            default:
                recommendations.add("Continue monitoring key metrics regularly");
                recommendations.add("Implement data-driven decision making");
        }
        
        return recommendations;
    }
    
    // Helper method to extract chart labels
    private static List<String> extractLabels(Map<String, Object> reportData) {
        List<String> labels = new ArrayList<>();
        
        // Extract time-based labels if available
        if (reportData.containsKey("startDate") && reportData.containsKey("endDate")) {
            labels.add("Start Period");
            labels.add("End Period");
        } else {
            // Default labels based on report type
            String reportType = (String) reportData.get("reportType");
            switch (reportType) {
                case "PROFIT_AND_LOSS":
                    labels.addAll(Arrays.asList("Income", "Expenses", "Net Profit"));
                    break;
                case "TRANSACTION_VOLUME":
                    labels.addAll(Arrays.asList("Successful", "Failed", "Pending"));
                    break;
                default:
                    labels.addAll(Arrays.asList("Category 1", "Category 2", "Category 3"));
            }
        }
        
        return labels;
    }
    
    // Helper method to extract datasets for charts
    private static List<Map<String, Object>> extractDatasets(Map<String, Object> reportData) {
        List<Map<String, Object>> datasets = new ArrayList<>();
        
        Map<String, Object> dataset = new HashMap<>();
        dataset.put("label", "Data Series");
        dataset.put("data", extractNumericValues(reportData));
        dataset.put("backgroundColor", Arrays.asList("#FF6384", "#36A2EB", "#FFCE56"));
        
        datasets.add(dataset);
        return datasets;
    }
    
    // Helper method to extract numeric values
    private static List<Number> extractNumericValues(Map<String, Object> reportData) {
        return reportData.values().stream()
                .filter(value -> value instanceof Number)
                .map(value -> (Number) value)
                .limit(3) // Limit to 3 values for demo
                .collect(Collectors.toList());
    }
    
    // Helper method to get default chart options
    private static Map<String, Object> getDefaultChartOptions(String chartType) {
        Map<String, Object> options = new HashMap<>();
        options.put("responsive", true);
        options.put("maintainAspectRatio", false);
        
        Map<String, Object> title = new HashMap<>();
        title.put("display", true);
        title.put("text", "Report Data Visualization");
        options.put("title", title);
        
        return options;
    }
}
