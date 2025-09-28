// Banking API utilities
class BankingAPI {
    static async makeRequest(url, options = {}) {
        try {
            const response = await fetch(url, {
                headers: {
                    'Content-Type': 'application/json',
                    ...options.headers
                },
                ...options
            });
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            
            return await response.json();
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    }

    // Account related API calls
    static async getUserAccounts() {
        return this.makeRequest('/api/customer/accounts');
    }

    static async getAccountBalance(accountId) {
        return this.makeRequest(`/api/customer/accounts/${accountId}/balance`);
    }

    // Beneficiary related API calls
    static async getBeneficiaries() {
        return this.makeRequest('/api/customer/beneficiaries');
    }

    static async addBeneficiary(beneficiaryData) {
        return this.makeRequest('/api/customer/beneficiaries', {
            method: 'POST',
            body: JSON.stringify(beneficiaryData)
        });
    }

    // Transaction related API calls
    static async getRecentTransactions(limit = 10) {
        return this.makeRequest(`/api/customer/transactions/recent?limit=${limit}`);
    }

    static async transferMoney(transferData) {
        return this.makeRequest('/api/customer/transfer', {
            method: 'POST',
            body: JSON.stringify(transferData)
        });
    }

    static async quickTransfer(transferData) {
        return this.makeRequest('/api/customer/quick-transfer', {
            method: 'POST',
            body: JSON.stringify(transferData)
        });
    }

    // Search and validation
    static async searchAccounts(query) {
        return this.makeRequest(`/api/customer/accounts/search?q=${encodeURIComponent(query)}`);
    }

    static async validateAccount(accountNumber) {
        return this.makeRequest(`/api/customer/accounts/validate?accountNumber=${encodeURIComponent(accountNumber)}`);
    }
}

// Utility functions
const BankingUtils = {
    formatCurrency: (amount, currency = 'PKR') => {
        return new Intl.NumberFormat('en-PK', {
            style: 'currency',
            currency: currency,
            minimumFractionDigits: 2
        }).format(amount);
    },

    formatAccountNumber: (accountNumber) => {
        // Format account number with spaces for better readability
        return accountNumber.replace(/(.{4})/g, '$1 ').trim();
    },

    validateAmount: (amount) => {
        const numAmount = parseFloat(amount);
        return !isNaN(numAmount) && numAmount > 0;
    },

    validateAccountNumber: (accountNumber) => {
        // Basic account number validation (adjust pattern as needed)
        const pattern = /^\d{10,16}$/;
        return pattern.test(accountNumber.replace(/\s/g, ''));
    },

    debounce: (func, wait) => {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    showNotification: (message, type = 'info') => {
        // Simple notification system (can be enhanced with toast libraries)
        const notification = document.createElement('div');
        notification.className = `notification notification-${type}`;
        notification.textContent = message;
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 15px 20px;
            border-radius: 5px;
            color: white;
            font-weight: 500;
            z-index: 10000;
            max-width: 300px;
            word-wrap: break-word;
        `;
        
        switch(type) {
            case 'success':
                notification.style.backgroundColor = '#059669';
                break;
            case 'error':
                notification.style.backgroundColor = '#dc2626';
                break;
            case 'warning':
                notification.style.backgroundColor = '#f59e0b';
                break;
            default:
                notification.style.backgroundColor = '#1e40af';
        }
        
        document.body.appendChild(notification);
        
        setTimeout(() => {
            notification.remove();
        }, 5000);
    }
};

// Export for use in other scripts
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { BankingAPI, BankingUtils };
}