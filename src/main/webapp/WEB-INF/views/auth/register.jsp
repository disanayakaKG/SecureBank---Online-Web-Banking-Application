<%-- filepath: /Users/dev/Documents/GitHub/online-web-bank/src/main/webapp/WEB-INF/views/auth/register.jsp --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Register" scope="request" />
<c:set var="contentPage" value="../auth/register-form.jsp" scope="request" />

<!-- Registration Form Content -->
<div class="auth-form-container">
    
    <!-- Form Header -->
    <div class="form-header">
        <h2 class="form-title">Create Your Account</h2>
        <p class="form-subtitle">Join thousands of satisfied customers</p>
    </div>
    
    <!-- Progress Steps -->
    <div class="registration-steps">
        <div class="step active" data-step="1">
            <span class="step-number">1</span>
            <span class="step-title">Personal Info</span>
        </div>
        <div class="step" data-step="2">
            <span class="step-number">2</span>
            <span class="step-title">Account Details</span>
        </div>
        <div class="step" data-step="3">
            <span class="step-number">3</span>
            <span class="step-title">Verification</span>
        </div>
    </div>
    
    <!-- Alert Messages -->
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert">
            <i class="icon-alert-circle"></i>
            <span>${error}</span>
        </div>
    </c:if>
    
    <!-- Registration Form -->
    <form id="registerForm" 
          class="auth-form multi-step-form" 
          data-validate="true" 
          data-submit="ajax" 
          data-action="register">
        
        <!-- Step 1: Personal Information -->
        <div class="form-step active" data-step="1">
            <h3 class="step-title">Personal Information</h3>
            
            <!-- Name Fields -->
            <div class="form-row">
                <div class="form-group">
                    <label for="firstName" class="form-label required">First Name</label>
                    <input type="text" 
                           id="firstName" 
                           name="firstName" 
                           class="form-control" 
                           placeholder="Enter your first name"
                           required
                           pattern="[a-zA-Z\s]{2,50}"
                           autocomplete="given-name">
                    <span class="form-error" id="firstName-error"></span>
                </div>
                
                <div class="form-group">
                    <label for="lastName" class="form-label required">Last Name</label>
                    <input type="text" 
                           id="lastName" 
                           name="lastName" 
                           class="form-control" 
                           placeholder="Enter your last name"
                           required
                           pattern="[a-zA-Z\s]{2,50}"
                           autocomplete="family-name">
                    <span class="form-error" id="lastName-error"></span>
                </div>
            </div>
            
            <!-- Email Field -->
            <div class="form-group">
                <label for="email" class="form-label required">Email Address</label>
                <div class="input-group">
                    <span class="input-group-text">
                        <i class="icon-mail"></i>
                    </span>
                    <input type="email" 
                           id="email" 
                           name="email" 
                           class="form-control" 
                           placeholder="Enter your email address"
                           required
                           autocomplete="email">
                </div>
                <span class="form-error" id="email-error"></span>
                <div class="form-help">
                    We'll send important account notifications to this email.
                </div>
            </div>
            
            <!-- NIC/Passport Field -->
            <div class="form-group">
                <label for="nicPassport" class="form-label required">NIC / Passport Number</label>
                <div class="input-group">
                    <span class="input-group-text">
                        <i class="icon-id-card"></i>
                    </span>
                    <input type="text" 
                           id="nicPassport" 
                           name="nicPassport" 
                           class="form-control" 
                           placeholder="Enter NIC or Passport number"
                           required
                           pattern="^([0-9]{9}[vVxX]|[0-9]{12})$">
                </div>
                <span class="form-error" id="nicPassport-error"></span>
                <div class="form-help">
                    Enter your Sri Lankan NIC (123456789V) or Passport number.
                </div>
            </div>
            
            <!-- Phone Number Field -->
            <div class="form-group">
                <label for="phoneNumber" class="form-label">Phone Number</label>
                <div class="input-group">
                    <span class="input-group-text">+94</span>
                    <input type="tel" 
                           id="phoneNumber" 
                           name="phoneNumber" 
                           class="form-control" 
                           placeholder="771234567"
                           pattern="[1-9][0-9]{8}"
                           autocomplete="tel">
                </div>
                <span class="form-error" id="phoneNumber-error"></span>
                <div class="form-help">
                    Optional: For SMS notifications and account recovery.
                </div>
            </div>
            
            <div class="form-actions">
                <button type="button" class="btn btn-primary btn-next" onclick="nextStep(1)">
                    Continue <i class="icon-arrow-right"></i>
                </button>
            </div>
        </div>
        
        <!-- Step 2: Account Security -->
        <div class="form-step" data-step="2">
            <h3 class="step-title">Account Security</h3>
            
            <!-- Password Field -->
            <div class="form-group">
                <label for="password" class="form-label required">Password</label>
                <div class="input-group">
                    <span class="input-group-text">
                        <i class="icon-lock"></i>
                    </span>
                    <input type="password" 
                           id="password" 
                           name="password" 
                           class="form-control" 
                           placeholder="Create a strong password"
                           required
                           autocomplete="new-password">
                    <button type="button" class="btn-password-toggle" onclick="togglePassword('password')">
                        <i class="icon-eye" id="password-eye"></i>
                    </button>
                </div>
                <span class="form-error" id="password-error"></span>
                
                <!-- Password Strength Indicator -->
                <div class="password-strength">
                    <div class="strength-bar">
                        <div class="strength-fill" id="strength-fill"></div>
                    </div>
                    <div class="strength-text" id="strength-text">Password strength</div>
                </div>
                
                <div class="form-help">
                    <strong>Password Requirements:</strong>
                    <ul class="requirements-list">
                        <li id="req-length">At least 8 characters</li>
                        <li id="req-upper">One uppercase letter</li>
                        <li id="req-lower">One lowercase letter</li>
                        <li id="req-number">One number</li>
                        <li id="req-special">One special character</li>
                    </ul>
                </div>
            </div>
            
            <!-- Confirm Password Field -->
            <div class="form-group">
                <label for="confirmPassword" class="form-label required">Confirm Password</label>
                <div class="input-group">
                    <span class="input-group-text">
                        <i class="icon-lock"></i>
                    </span>
                    <input type="password" 
                           id="confirmPassword" 
                           name="confirmPassword" 
                           class="form-control" 
                           placeholder="Re-enter your password"
                           required
                           autocomplete="new-password">
                    <button type="button" class="btn-password-toggle" onclick="togglePassword('confirmPassword')">
                        <i class="icon-eye" id="confirmPassword-eye"></i>
                    </button>
                </div>
                <span class="form-error" id="confirmPassword-error"></span>
            </div>
            
            <!-- Address Field -->
            <div class="form-group">
                <label for="address" class="form-label">Address</label>
                <textarea id="address" 
                          name="address" 
                          class="form-control" 
                          placeholder="Enter your residential address"
                          rows="3"
                          maxlength="500"
                          autocomplete="street-address"></textarea>
                <span class="form-error" id="address-error"></span>
                <div class="form-help">
                    Optional: This helps us serve you better and may be required for certain services.
                </div>
            </div>
            
            <div class="form-actions">
                <button type="button" class="btn btn-secondary btn-prev" onclick="prevStep(2)">
                    <i class="icon-arrow-left"></i> Back
                </button>
                <button type="button" class="btn btn-primary btn-next" onclick="nextStep(2)">
                    Continue <i class="icon-arrow-right"></i>
                </button>
            </div>
        </div>
        
        <!-- Step 3: Terms & Verification -->
        <div class="form-step" data-step="3">
            <h3 class="step-title">Terms & Verification</h3>
            
            <!-- Account Type -->
            <div class="form-group">
                <label class="form-label">Account Type</label>
                <div class="account-type-selection">
                    <div class="account-type-option active" data-type="personal">
                        <div class="option-icon">
                            <i class="icon-user"></i>
                        </div>
                        <div class="option-content">
                            <h4>Personal Account</h4>
                            <p>For individual customers</p>
                        </div>
                    </div>
                </div>
                <input type="hidden" id="accountType" name="accountType" value="personal">
            </div>
            
            <!-- Terms and Conditions -->
            <div class="form-group">
                <div class="form-check">
                    <input type="checkbox" 
                           id="agreeTerms" 
                           name="agreeTerms" 
                           class="form-check-input"
                           required>
                    <label for="agreeTerms" class="form-check-label">
                        I agree to the 
                        <a href="${pageContext.request.contextPath}/terms" target="_blank">
                            Terms and Conditions
                        </a> and 
                        <a href="${pageContext.request.contextPath}/privacy" target="_blank">
                            Privacy Policy
                        </a>
                    </label>
                </div>
                <span class="form-error" id="agreeTerms-error"></span>
            </div>
            
            <!-- Marketing Consent -->
            <div class="form-group">
                <div class="form-check">
                    <input type="checkbox" 
                           id="marketingConsent" 
                           name="marketingConsent" 
                           class="form-check-input">
                    <label for="marketingConsent" class="form-check-label">
                        I would like to receive promotional offers and banking updates via email and SMS
                    </label>
                </div>
            </div>
            
            <!-- Two-Factor Authentication -->
            <div class="form-group">
                <div class="form-check">
                    <input type="checkbox" 
                           id="twoFactorEnabled" 
                           name="twoFactorEnabled" 
                           class="form-check-input"
                           checked>
                    <label for="twoFactorEnabled" class="form-check-label">
                        <strong>Enable Two-Factor Authentication (Recommended)</strong>
                        <span class="security-badge">More Secure</span>
                    </label>
                </div>
                <div class="form-help">
                    Adds an extra layer of security to your account using SMS or email verification.
                </div>
            </div>
            
            <div class="form-actions">
                <button type="button" class="btn btn-secondary btn-prev" onclick="prevStep(3)">
                    <i class="icon-arrow-left"></i> Back
                </button>
                <button type="submit" class="btn btn-success btn-register">
                    <i class="icon-user-plus"></i>
                    <span class="btn-text">Create Account</span>
                    <span class="loading-spinner hidden">
                        <i class="icon-loader"></i>
                    </span>
                </button>
            </div>
        </div>
        
    </form>
    
    <!-- Login Link -->
    <div class="form-footer">
        <p class="login-prompt">
            Already have an account? 
            <a href="${pageContext.request.contextPath}/auth/login" class="login-link">
                Sign In Here
            </a>
        </p>
    </div>
    
</div>

<!-- Registration-specific JavaScript -->
<script>
let currentStep = 1;
const totalSteps = 3;

document.addEventListener('DOMContentLoaded', function() {
    const registerForm = document.getElementById('registerForm');
    
    // Password strength checking
    document.getElementById('password').addEventListener('input', function() {
        checkPasswordStrength(this.value);
    });
    
    // Confirm password matching
    document.getElementById('confirmPassword').addEventListener('input', function() {
        checkPasswordMatch();
    });
    
    // Handle form submission
    registerForm.addEventListener('submit', async function(e) {
        e.preventDefault();
        await submitRegistration();
    });
    
    // Real-time validation
    registerForm.querySelectorAll('input').forEach(input => {
        input.addEventListener('blur', function() {
            window.bankingValidator.validateField(this);
        });
    });
});

function nextStep(step) {
    if (validateStep(step)) {
        if (step < totalSteps) {
            showStep(step + 1);
        }
    }
}

function prevStep(step) {
    if (step > 1) {
        showStep(step - 1);
    }
}

function showStep(stepNumber) {
    // Hide all steps
    document.querySelectorAll('.form-step').forEach(step => {
        step.classList.remove('active');
    });
    
    // Show current step
    document.querySelector(`.form-step[data-step="${stepNumber}"]`).classList.add('active');
    
    // Update progress
    document.querySelectorAll('.registration-steps .step').forEach((step, index) => {
        if (index + 1 <= stepNumber) {
            step.classList.add('active');
        } else {
            step.classList.remove('active');
        }
    });
    
    currentStep = stepNumber;
}

function validateStep(step) {
    const stepElement = document.querySelector(`.form-step[data-step="${step}"]`);
    const inputs = stepElement.querySelectorAll('input[required]');
    let isValid = true;
    
    inputs.forEach(input => {
        window.bankingValidator.validateField(input);
        if (input.classList.contains('error')) {
            isValid = false;
        }
    });
    
    // Additional step-specific validation
    if (step === 2) {
        if (!checkPasswordMatch()) {
            isValid = false;
        }
    }
    
    if (step === 3) {
        const agreeTerms = document.getElementById('agreeTerms');
        if (!agreeTerms.checked) {
            showFieldError(agreeTerms, 'You must agree to the terms and conditions');
            isValid = false;
        }
    }
    
    return isValid;
}

function checkPasswordStrength(password) {
    const requirements = {
        length: password.length >= 8,
        upper: /[A-Z]/.test(password),
        lower: /[a-z]/.test(password),
        number: /\d/.test(password),
        special: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)
    };
    
    // Update requirement indicators
    Object.keys(requirements).forEach(req => {
        const element = document.getElementById(`req-${req}`);
        if (element) {
            element.classList.toggle('met', requirements[req]);
        }
    });
    
    // Calculate strength
    const metCount = Object.values(requirements).filter(Boolean).length;
    const strength = metCount / 5;
    
    const strengthFill = document.getElementById('strength-fill');
    const strengthText = document.getElementById('strength-text');
    
    if (strengthFill && strengthText) {
        strengthFill.style.width = (strength * 100) + '%';
        
        if (strength < 0.4) {
            strengthFill.className = 'strength-fill weak';
            strengthText.textContent = 'Weak password';
        } else if (strength < 0.8) {
            strengthFill.className = 'strength-fill medium';
            strengthText.textContent = 'Medium password';
        } else {
            strengthFill.className = 'strength-fill strong';
            strengthText.textContent = 'Strong password';
        }
    }
    
    return strength >= 0.8;
}

function checkPasswordMatch() {
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;
    const confirmPasswordField = document.getElementById('confirmPassword');
    
    if (confirmPassword && password !== confirmPassword) {
        showFieldError(confirmPasswordField, 'Passwords do not match');
        return false;
    } else {
        clearFieldError(confirmPasswordField);
        return true;
    }
}

async function submitRegistration() {
    // Final validation
    if (!validateStep(1) || !validateStep(2) || !validateStep(3)) {
        window.bankingAPI.showMessage('Please complete all required fields correctly', 'error');
        return;
    }
    
    const formData = new FormData(document.getElementById('registerForm'));
    const registrationData = Object.fromEntries(formData.entries());
    
    // Add boolean conversions
    registrationData.twoFactorEnabled = formData.get('twoFactorEnabled') === 'on';
    registrationData.marketingConsent = formData.get('marketingConsent') === 'on';
    registrationData.agreeTerms = formData.get('agreeTerms') === 'on';
    
    const submitButton = document.querySelector('.btn-register');
    const buttonText = submitButton.querySelector('.btn-text');
    const loadingSpinner = submitButton.querySelector('.loading-spinner');
    
    try {
        // Show loading state
        submitButton.disabled = true;
        buttonText.textContent = 'Creating Account...';
        loadingSpinner.classList.remove('hidden');
        
        // Submit registration
        const result = await window.bankingAPI.auth.register(registrationData);
        
        if (result.success) {
            // Success
            window.bankingAPI.showMessage('Account created successfully! Please check your email for verification instructions.', 'success');
            
            setTimeout(() => {
                window.location.href = '${pageContext.request.contextPath}/auth/login?message=Registration successful. Please sign in.';
            }, 3000);
            
        } else {
            // Handle registration errors
            handleRegistrationError(result);
        }
        
    } catch (error) {
        console.error('Registration error:', error);
        window.bankingAPI.showMessage('Registration failed. Please try again.', 'error');
    } finally {
        // Restore button state
        submitButton.disabled = false;
        buttonText.textContent = 'Create Account';
        loadingSpinner.classList.add('hidden');
    }
}

function handleRegistrationError(result) {
    if (result.errorDetails) {
        // Show field-specific errors
        if (result.errorDetails.includes('email')) {
            showFieldError(document.getElementById('email'), 'Email address is already registered');
            showStep(1);
        } else if (result.errorDetails.includes('nicPassport')) {
            showFieldError(document.getElementById('nicPassport'), 'NIC/Passport number is already registered');
            showStep(1);
        } else {
            window.bankingAPI.showMessage(result.message, 'error');
        }
    } else {
        window.bankingAPI.showMessage(result.message || 'Registration failed', 'error');
    }
}

function togglePassword(inputId) {
    const input = document.getElementById(inputId);
    const icon = document.getElementById(inputId + '-eye');
    
    if (input.type === 'password') {
        input.type = 'text';
        icon.className = 'icon-eye-off';
    } else {
        input.type = 'password';
        icon.className = 'icon-eye';
    }
}

function showFieldError(input, message) {
    const errorElement = input.parentNode.parentNode.querySelector('.form-error') || 
                        input.parentNode.querySelector('.form-error');
    
    if (errorElement) {
        errorElement.textContent = message;
        input.classList.add('error');
    }
}

function clearFieldError(input) {
    const errorElement = input.parentNode.parentNode.querySelector('.form-error') || 
                        input.parentNode.querySelector('.form-error');
    
    if (errorElement) {
        errorElement.textContent = '';
        input.classList.remove('error');
    }
}
</script>