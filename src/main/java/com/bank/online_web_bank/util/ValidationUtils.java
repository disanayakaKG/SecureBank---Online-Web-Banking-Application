package com.bank.online_web_bank.util;

import java.util.regex.Pattern;

/**
 * ValidationUtils - University Level Validation Utilities
 * Sri Lankan banking specific validation methods
 */
public class ValidationUtils {
    
    // Sri Lankan validation patterns
    private static final Pattern OLD_NIC_PATTERN = Pattern.compile("^[0-9]{9}[vVxX]$");
    private static final Pattern NEW_NIC_PATTERN = Pattern.compile("^[0-9]{12}$");
    private static final Pattern PASSPORT_PATTERN = Pattern.compile("^[A-Z][0-9]{7}$");
    private static final Pattern SRI_LANKAN_PHONE_PATTERN = Pattern.compile("^(\\+94|0)?[1-9][0-9]{8}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    // Password validation patterns
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$");
    
    /**
     * Validate Sri Lankan NIC (old or new format)
     */
    public static boolean isValidSriLankanNIC(String nic) {
        if (nic == null || nic.trim().isEmpty()) {
            return false;
        }
        
        String cleanNic = nic.trim().toUpperCase();
        return OLD_NIC_PATTERN.matcher(cleanNic).matches() || 
               NEW_NIC_PATTERN.matcher(cleanNic).matches();
    }
    
    /**
     * Validate passport format
     */
    public static boolean isValidPassport(String passport) {
        if (passport == null || passport.trim().isEmpty()) {
            return false;
        }
        
        return PASSPORT_PATTERN.matcher(passport.trim().toUpperCase()).matches();
    }
    
    /**
     * Validate NIC or Passport
     */
    public static boolean isValidNicOrPassport(String nicPassport) {
        return isValidSriLankanNIC(nicPassport) || isValidPassport(nicPassport);
    }
    
    /**
     * Validate Sri Lankan phone number
     */
    public static boolean isValidSriLankanPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        String cleanPhone = phone.replaceAll("\\s+", "");
        return SRI_LANKAN_PHONE_PATTERN.matcher(cleanPhone).matches();
    }
    
    /**
     * Normalize Sri Lankan phone number to +94 format
     */
    public static String normalizeSriLankanPhone(String phone) {
        if (!isValidSriLankanPhone(phone)) {
            return phone;
        }
        
        String normalized = phone.replaceAll("\\s+", "");
        if (normalized.startsWith("0")) {
            return "+94" + normalized.substring(1);
        } else if (!normalized.startsWith("+94")) {
            return "+94" + normalized;
        }
        return normalized;
    }
    
    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    /**
     * Validate password strength for banking
     */
    public static boolean isValidBankingPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 100) {
            return false;
        }
        
        return PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Validate name format (letters, spaces, dots, hyphens, apostrophes)
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        
        String trimmedName = name.trim();
        if (trimmedName.length() < 2 || trimmedName.length() > 50) {
            return false;
        }
        
        return trimmedName.matches("^[a-zA-Z\\s.'-]+$");
    }
    
    /**
     * Validate account number format
     */
    public static boolean isValidAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return false;
        }
        
        String clean = accountNumber.trim();
        return clean.length() >= 8 && clean.length() <= 20 && clean.matches("^[0-9]+$");
    }
    
    /**
     * Check if string is null or empty
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Check if string is not null and not empty
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * Clean and trim string
     */
    public static String cleanString(String str) {
        return str == null ? null : str.trim();
    }
    
    /**
     * Validate address format (basic check)
     */
    public static boolean isValidAddress(String address) {
        if (isEmpty(address)) {
            return false;
        }
        
        String trimmed = address.trim();
        return trimmed.length() >= 10 && trimmed.length() <= 1000 && 
               trimmed.matches(".*[a-zA-Z].*"); // Must contain at least one letter
    }
}