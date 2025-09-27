/**
 * Banking API Client for Sri Lanka Online Banking
 * Handles all API communications with the backend
 */

class BankingAPI {
    
    constructor() {
        this.baseURL = '';  // Empty for same domain
        this.timeout = 30000; // 30 seconds
        
        // Initialize auth methods
        this.auth = {
            login: async (loginData) => {
                try {
                    const response = await fetch('/api/auth/login', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                        },
                        body: JSON.stringify(loginData)
                    });
                    
                    const result = await response.json();
                    return result;
                } catch (error) {
                    console.error('Login API error:', error);
                    throw new Error('Network error during login');
                }
            },

            logout: async () => {
                try {
                    const response = await fetch('/api/auth/logout', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                        }
                    });
                    
                    const result = await response.json();
                    return result;
                } catch (error) {
                    console.error('Logout API error:', error);
                    return { success: false, message: 'Logout failed' };
                }
            },

            checkAccountStatus: async (email) => {
                try {
                    const response = await fetch(`/api/auth/account-status?email=${encodeURIComponent(email)}`);
                    const result = await response.json();
                    return result;
                } catch (error) {
                    console.error('Account status check error:', error);
                    return { success: false, message: 'Status check failed' };
                }
            },

            checkSessionStatus: async () => {
                try {
                    const response = await fetch('/api/auth/session/status');
                    const result = await response.json();
                    return result;
                } catch (error) {
                    console.error('Session status check error:', error);
                    return { success: false, message: 'Session check failed' };
                }
            }
        };

        // Initialize customer methods
        this.customer = {
            getProfile: async () => {
                return await this.get('/api/customer/profile');
            },

            getAccounts: async () => {
                return await this.get('/api/customer/accounts');
            },

            getAccountBalance: async (accountId) => {
                return await this.get(`/api/customer/accounts/${accountId}/balance`);
            },

            getTransactions: async (page = 0, size = 10) => {
                return await this.get(`/api/customer/transactions?page=${page}&size=${size}`);
            },

            transferMoney: async (transferData) => {
                return await this.post('/api/customer/transactions/transfer', transferData);
            },

            getDashboard: async () => {
                return await this.get('/api/customer/dashboard');
            },

            addBeneficiary: async (beneficiaryData) => {
                return await this.post('/api/customer/beneficiaries', beneficiaryData);
            },

            updateProfile: async (profileData) => {
                return await this.put('/api/customer/profile', profileData);
            },

            createSupportTicket: async (ticketData) => {
                return await this.post('/api/customer/support/tickets', ticketData);
            }
        };
    }

    // Base HTTP methods
    async get(url) {
        try {
            const response = await fetch(url, {
                method: 'GET',
                headers: { 'Content-Type': 'application/json' }
            });
            
            return await this.handleResponse(response);
        } catch (error) {
            console.error('GET request failed:', error);
            throw new Error('Network error during GET request');
        }
    }

    async post(url, data) {
        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });
            
            return await this.handleResponse(response);
        } catch (error) {
            console.error('POST request failed:', error);
            throw new Error('Network error during POST request');
        }
    }

    async put(url, data) {
        try {
            const response = await fetch(url, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });
            
            return await this.handleResponse(response);
        } catch (error) {
            console.error('PUT request failed:', error);
            throw new Error('Network error during PUT request');
        }
    }

    async delete(url) {
        try {
            const response = await fetch(url, {
                method: 'DELETE',
                headers: { 'Content-Type': 'application/json' }
            });
            
            return await this.handleResponse(response);
        } catch (error) {
            console.error('DELETE request failed:', error);
            throw new Error('Network error during DELETE request');
        }
    }

    // Helper method to handle API responses
    async handleResponse(response) {
        try {
            const result = await response.json();
            
            // Return the result regardless of HTTP status
            // Let the calling code handle success/failure based on result.success
            return result;
        } catch (error) {
            console.error('Response parsing failed:', error);
            return {
                success: false,
                message: 'Failed to parse server response',
                errorDetails: error.message
            };
        }
    }

    // Utility methods
    showMessage(message, type = 'info') {
        // Simple alert for now - can be enhanced with toast notifications
        if (type === 'success') {
            console.log('✅ ' + message);
        } else if (type === 'error') {
            console.error('❌ ' + message);
        } else {
            console.info('ℹ️ ' + message);
        }
    }

    // Handle API errors consistently
    handleAPIError(result) {
        if (result && result.message) {
            this.showMessage(result.message, 'error');
        } else {
            this.showMessage('An unexpected error occurred', 'error');
        }
    }

    // Health check method
    async healthCheck() {
        try {
            const response = await fetch('/api/auth/health');
            return await response.json();
        } catch (error) {
            console.error('Health check failed:', error);
            return { success: false };
        }
    }

    // Utility method to format currency
    formatCurrency(amount) {
        return new Intl.NumberFormat('en-LK', {
            style: 'currency',
            currency: 'LKR'
        }).format(amount);
    }

    // Utility method to format date
    formatDate(dateString) {
        return new Date(dateString).toLocaleDateString('en-LK', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }
}

// Initialize global API instance
window.bankingAPI = new BankingAPI();

// Test connection when page loads
document.addEventListener('DOMContentLoaded', async function() {
    try {
        const health = await window.bankingAPI.healthCheck();
        if (health.success) {
            console.log('✅ Banking API connected successfully');
        } else {
            console.warn('⚠️ Banking API health check failed');
        }
    } catch (error) {
        console.warn('⚠️ Banking API health check failed:', error);
    }
});
