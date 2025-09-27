/* Banking Form Validation - Sri Lankan Banking Context */

class BankingValidator {
    
    constructor() {
        this.patterns = {
            email: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
            phone: /^(\+94|0)?[1-9][0-9]{8}$/,
            nic: /^([0-9]{9}[vVxX]|[0-9]{12})$/,
            amount: /^\d+(\.\d{1,2})?$/,
            accountNumber: /^[0-9]{8,20}$/
        };
    }

    // Email validation
    validateEmail(email) {
        if (!email) return { valid: false, message: 'Email is required' };
        if (!this.patterns.email.test(email)) {
            return { valid: false, message: 'Invalid email format' };
        }
        return { valid: true, message: '' };
    }

    // Password strength validation
    validatePassword(password) {
        if (!password) return { valid: false, message: 'Password is required' };
        if (password.length < 8) {
            return { valid: false, message: 'Password must be at least 8 characters' };
        }
        return { valid: true, message: '' };
    }

    // Login form validation
    validateLoginForm(formData) {
        const errors = {};
        
        const emailValidation = this.validateEmail(formData.email);
        if (!emailValidation.valid) errors.email = emailValidation.message;
        
        if (!formData.password) errors.password = 'Password is required';
        
        return {
            valid: Object.keys(errors).length === 0,
            errors: errors
        };
    }

    // Registration form validation
    validateRegistrationForm(formData) {
        const errors = {};
        
        if (!formData.firstName) errors.firstName = 'First name is required';
        if (!formData.lastName) errors.lastName = 'Last name is required';
        
        const emailValidation = this.validateEmail(formData.email);
        if (!emailValidation.valid) errors.email = emailValidation.message;
        
        const passwordValidation = this.validatePassword(formData.password);
        if (!passwordValidation.valid) errors.password = passwordValidation.message;
        
        if (formData.password !== formData.confirmPassword) {
            errors.confirmPassword = 'Passwords do not match';
        }
        
        const nicValidation = this.validateNIC(formData.nicPassport);
        if (!nicValidation.valid) errors.nicPassport = nicValidation.message;
        
        const phoneValidation = this.validatePhone(formData.phoneNumber);
        if (!phoneValidation.valid) errors.phoneNumber = phoneValidation.message;
        
        return {
            valid: Object.keys(errors).length === 0,
            errors: errors
        };
    }

    // Transfer form validation
    validateTransferForm(formData) {
        const errors = {};
        
        if (!formData.fromAccountId) errors.fromAccountId = 'Source account is required';
        if (!formData.amount) errors.amount = 'Amount is required';
        
        const amountValidation = this.validateAmount(formData.amount, 1.00);
        if (!amountValidation.valid) errors.amount = amountValidation.message;
        
        if (formData.isExternalTransfer) {
            if (!formData.externalAccountNumber) {
                errors.externalAccountNumber = 'Beneficiary account number is required';
            }
            if (!formData.beneficiaryName) {
                errors.beneficiaryName = 'Beneficiary name is required';
            }
            if (!formData.externalBankName) {
                errors.externalBankName = 'Beneficiary bank name is required';
            }
        } else if (!formData.toAccountId) {
            errors.toAccountId = 'Destination account is required';
        }
        
        return {
            valid: Object.keys(errors).length === 0,
            errors: errors
        };
    }

    // Add beneficiary form validation
    validateBeneficiaryForm(formData) {
        const errors = {};
        
        if (!formData.beneficiaryName) {
            errors.beneficiaryName = 'Beneficiary name is required';
        }
        
        const accountValidation = this.validateAccountNumber(formData.beneficiaryAccountNumber);
        if (!accountValidation.valid) {
            errors.beneficiaryAccountNumber = accountValidation.message;
        }
        
        if (!formData.bankName) {
            errors.bankName = 'Bank name is required';
        }
        
        if (formData.email) {
            const emailValidation = this.validateEmail(formData.email);
            if (!emailValidation.valid) errors.email = emailValidation.message;
        }
        
        if (formData.phoneNumber) {
            const phoneValidation = this.validatePhone(formData.phoneNumber);
            if (!phoneValidation.valid) errors.phoneNumber = phoneValidation.message;
        }
        
        return {
            valid: Object.keys(errors).length === 0,
            errors: errors
        };
    }

    // Real-time validation for form fields
    attachRealTimeValidation(formId) {
        const form = document.getElementById(formId);
        if (!form) return;

        const inputs = form.querySelectorAll('input, select, textarea');
        
        inputs.forEach(input => {
            input.addEventListener('blur', () => {
                this.validateField(input);
            });

            input.addEventListener('input', () => {
                this.clearFieldError(input);
            });
        });
    }

    // Validate individual field
    validateField(input) {
        const fieldName = input.name;
        const fieldValue = input.value;
        let validation;

        switch (fieldName) {
            case 'email':
                validation = this.validateEmail(fieldValue);
                break;
            case 'password':
                validation = this.validatePassword(fieldValue);
                break;
            case 'phoneNumber':
                validation = this.validatePhone(fieldValue);
                break;
            case 'nicPassport':
                validation = this.validateNIC(fieldValue);
                break;
            case 'amount':
                validation = this.validateAmount(fieldValue);
                break;
            case 'beneficiaryAccountNumber':
                validation = this.validateAccountNumber(fieldValue);
                break;
            default:
                return;
        }

        if (!validation.valid) {
            this.showFieldError(input, validation.message);
        } else {
            this.clearFieldError(input);
        }
    }

    // Show field error
    showFieldError(input, message) {
        this.clearFieldError(input);
        
        input.classList.add('error');
        
        const errorDiv = document.createElement('div');
        errorDiv.className = 'form-error';
        errorDiv.textContent = message;
        
        input.parentNode.appendChild(errorDiv);
    }

    // Clear field error
    clearFieldError(input) {
        input.classList.remove('error');
        
        const existingError = input.parentNode.querySelector('.form-error');
        if (existingError) {
            existingError.remove();
        }
    }

    // Utility: Format Sri Lankan phone number
    formatSriLankanPhone(phone) {
        if (!phone) return '';
        
        let cleaned = phone.replace(/\D/g, '');
        
        if (cleaned.startsWith('0')) {
            cleaned = '94' + cleaned.substring(1);
        }
        
        if (!cleaned.startsWith('94')) {
            cleaned = '94' + cleaned;
        }
        
        return '+' + cleaned;
    }

    // Utility: Format amount with LKR currency
    formatAmount(amount) {
        const num = parseFloat(amount);
        if (isNaN(num)) return 'LKR 0.00';
        return 'LKR ' + num.toLocaleString('en-LK', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    // Sri Lankan NIC validation
    validateNIC(nic) {
        if (!nic) return { valid: false, message: 'NIC/Passport is required' };
        const nicPattern = /^([0-9]{9}[vVxX]|[0-9]{12})$/;
        if (!nicPattern.test(nic)) {
            return { valid: false, message: 'Invalid NIC format' };
        }
        return { valid: true, message: '' };
    }

    // Sri Lankan phone validation
    validatePhone(phone) {
        if (!phone) return { valid: true, message: '' }; // Optional field
        const phonePattern = /^(\+94|0)?[1-9][0-9]{8}$/;
        if (!phonePattern.test(phone)) {
            return { valid: false, message: 'Invalid Sri Lankan phone number' };
        }
        return { valid: true, message: '' };
    }

    // Amount validation (LKR)
    validateAmount(amount, min = 0.01, max = 50000000) {
        if (!amount) return { valid: false, message: 'Amount is required' };
        const amountPattern = /^\d+(\.\d{1,2})?$/;
        if (!amountPattern.test(amount)) {
            return { valid: false, message: 'Invalid amount format' };
        }
        
        const numAmount = parseFloat(amount);
        if (numAmount < min) {
            return { valid: false, message: `Amount must be at least LKR ${min.toFixed(2)}` };
        }
        if (numAmount > max) {
            return { valid: false, message: `Amount cannot exceed LKR ${max.toLocaleString()}` };
        }
        
        return { valid: true, message: '' };
    }

}

// Initialize global validator
window.bankingValidator = new BankingValidator();

// Auto-attach validation to forms with data-validate attribute
document.addEventListener('DOMContentLoaded', function() {
    const formsToValidate = document.querySelectorAll('form[data-validate]');
    formsToValidate.forEach(form => {
        window.bankingValidator.attachRealTimeValidation(form.id);
    });
});
