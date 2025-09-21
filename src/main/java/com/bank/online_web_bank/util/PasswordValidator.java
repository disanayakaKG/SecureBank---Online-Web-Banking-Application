package com.bank.online_web_bank.util;

import java.util.ArrayList;
import java.util.List;

/**
 * PasswordValidator - University Level Password Validation
 * Banking-specific password strength validation
 */
public class PasswordValidator {
    
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 100;
    
    /**
     * Validate password and return list of validation errors
     */
    public static List<String> validatePassword(String password) {
        List<String> errors = new ArrayList<>();
        
        if (password == null) {
            errors.add("Password is required");
            return errors;
        }
        
        if (password.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters long");
        }
        
        if (password.length() > MAX_LENGTH) {
            errors.add("Password cannot exceed " + MAX_LENGTH + " characters");
        }
        
        if (!password.matches(".*[a-z].*")) {
            errors.add("Password must contain at least one lowercase letter");
        }
        
        if (!password.matches(".*[A-Z].*")) {
            errors.add("Password must contain at least one uppercase letter");
        }
        
        if (!password.matches(".*[0-9].*")) {
            errors.add("Password must contain at least one number");
        }
        
        if (!password.matches(".*[@$!%*?&].*")) {
            errors.add("Password must contain at least one special character (@$!%*?&)");
        }
        
        // Banking specific checks
        if (password.toLowerCase().contains("password") || 
            password.toLowerCase().contains("bank") ||
            password.toLowerCase().contains("admin")) {
            errors.add("Password cannot contain common words like 'password', 'bank', or 'admin'");
        }
        
        return errors;
    }
    
    /**
     * Check if password is strong enough for banking
     */
    public static boolean isStrongPassword(String password) {
        return validatePassword(password).isEmpty();
    }
    
    /**
     * Get password strength score (0-5)
     */
    public static int getPasswordStrength(String password) {
        if (password == null) return 0;
        
        int score = 0;
        
        if (password.length() >= MIN_LENGTH) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[@$!%*?&].*")) score++;
        
        return score;
    }
    
    /**
     * Get password strength description
     */
    public static String getPasswordStrengthDescription(String password) {
        int strength = getPasswordStrength(password);
        
        switch (strength) {
            case 0:
            case 1: return "Very Weak";
            case 2: return "Weak";
            case 3: return "Fair";
            case 4: return "Good";
            case 5: return "Strong";
            default: return "Unknown";
        }
    }
}