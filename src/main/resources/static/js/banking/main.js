/* Banking Main JavaScript - Core Functions & UI Integration */

class BankingApp {
    
    constructor() {
        this.currentUser = null;
        this.currentPage = window.location.pathname;
        this.refreshInterval = null;
        
        this.init();
    }

    async init() {
        try {
            // Initialize app based on current page
            await this.loadUserSession();
            this.setupEventListeners();
            this.initPageSpecificFeatures();
            this.startPeriodicUpdates();
            
            console.log('Banking App initialized successfully');
        } catch (error) {
            console.error('Banking App initialization failed:', error);
        }
    }

    // Load user session information
    async loadUserSession() {
        if (this.isPublicPage()) return;

        try {
            const sessionResult = await window.bankingAPI.auth.checkSessionStatus();
            if (sessionResult.success && sessionResult.data && sessionResult.data.isValid) {
                this.currentUser = {
                    userId: sessionResult.data.userId,
                    role: sessionResult.data.userRole,
                    sessionId: sessionResult.data.sessionId
                };
                
                this.updateUserInterface();
            }
        } catch (error) {
            console.error('Failed to load user session:', error);
        }
    }

    // Setup global event listeners
    setupEventListeners() {
        // Logout functionality
        const logoutButtons = document.querySelectorAll('[data-action="logout"]');
        logoutButtons.forEach(button => {
            button.addEventListener('click', this.handleLogout.bind(this));
        });

        // Form submissions
        const forms = document.querySelectorAll('form[data-submit="ajax"]');
        forms.forEach(form => {
            form.addEventListener('submit', this.handleFormSubmit.bind(this));
        });

        // Amount input formatting
        const amountInputs = document.querySelectorAll('input[data-type="amount"]');
        amountInputs.forEach(input => {
            input.addEventListener('input', this.formatAmountInput.bind(this));
        });

        // Account selection
        const accountSelectors = document.querySelectorAll('select[data-type="account"]');
        accountSelectors.forEach(select => {
            select.addEventListener('change', this.handleAccountSelection.bind(this));
        });

        // Modal triggers
        document.addEventListener('click', (e) => {
            if (e.target.matches('[data-modal-target]')) {
                this.openModal(e.target.dataset.modalTarget);
            }
            if (e.target.matches('[data-modal-close]')) {
                this.closeModal();
            }
        });
    }

    // Initialize page-specific features
    initPageSpecificFeatures() {
        switch (this.currentPage) {
            case '/customer/dashboard':
                this.initDashboard();
                break;
            case '/customer/accounts':
                this.initAccountsPage();
                break;
            case '/customer/transactions':
                this.initTransactionsPage();
                break;
            case '/customer/transfer':
                this.initTransferPage();
                break;
            case '/customer/beneficiaries':
                this.initBeneficiariesPage();
                break;
            case '/customer/loans':
                this.initLoansPage();
                break;
            default:
                console.log('No specific initialization for this page');
        }
    }

    // Dashboard initialization
    async initDashboard() {
        try {
            const dashboardData = await window.bankingAPI.customer.getDashboard();
            if (dashboardData.success) {
                this.populateDashboard(dashboardData.data);
            }
        } catch (error) {
            console.error('Dashboard initialization failed:', error);
        }
    }

    // Populate dashboard with data
    populateDashboard(data) {
        // Update account summaries
        const accountsContainer = document.getElementById('accounts-summary');
        if (accountsContainer && data.accounts) {
            accountsContainer.innerHTML = data.accounts.map(account => `
                <div class="account-card" data-account-id="${account.accountId}">
                    <div class="account-header">
                        <span class="account-type">${account.accountType}</span>
                        <span class="account-status status-${account.status.toLowerCase()}">${account.status}</span>
                    </div>
                    <div class="account-number">${account.accountNumber}</div>
                    <div class="account-balance">
                        <span class="balance-amount">${this.formatCurrency(account.balance)}</span>
                        <span class="balance-label">Available Balance</span>
                    </div>
                </div>
            `).join('');
        }

        // Update recent transactions
        const transactionsContainer = document.getElementById('recent-transactions');
        if (transactionsContainer && data.recentTransactions) {
            transactionsContainer.innerHTML = data.recentTransactions.map(transaction => `
                <div class="transaction-item" data-transaction-id="${transaction.transactionId}">
                    <div class="transaction-details">
                        <span class="transaction-type">${transaction.transactionType}</span>
                        <span class="transaction-description">${transaction.description}</span>
                        <span class="transaction-date">${this.formatDate(transaction.createdAt)}</span>
                    </div>
                    <div class="transaction-amount ${transaction.transactionType === 'DEPOSIT' ? 'credit' : 'debit'}">
                        ${this.formatCurrency(transaction.amount)}
                    </div>
                </div>
            `).join('');
        }

        // Update totals
        this.updateElement('total-balance', this.formatCurrency(data.totalBalance || 0));
        this.updateElement('total-accounts', data.totalAccounts || 0);
        this.updateElement('active-loans', data.totalLoans || 0);
    }

    // Handle form submissions
    async handleFormSubmit(event) {
        event.preventDefault();
        
        const form = event.target;
        const formData = new FormData(form);
        const jsonData = Object.fromEntries(formData.entries());
        
        const submitButton = form.querySelector('button[type="submit"]');
        const originalText = submitButton.textContent;
        
        try {
            // Show loading state
            submitButton.disabled = true;
            submitButton.textContent = 'Processing...';
            
            // Determine API endpoint based on form action
            const action = form.dataset.action;
            let result;
            
            switch (action) {
                case 'transfer-money':
                    result = await window.bankingAPI.customer.transferMoney(jsonData);
                    break;
                case 'add-beneficiary':
                    result = await window.bankingAPI.customer.addBeneficiary(jsonData);
                    break;
                case 'create-support-ticket':
                    result = await window.bankingAPI.customer.createSupportTicket(jsonData);
                    break;
                case 'update-profile':
                    result = await window.bankingAPI.customer.updateProfile(jsonData);
                    break;
                default:
                    throw new Error('Unknown form action: ' + action);
            }
            
            // Handle result
            if (result.success) {
                window.bankingAPI.showMessage(result.message || 'Operation completed successfully', 'success');
                
                // Refresh page or redirect based on action
                if (action === 'transfer-money' && result.data) {
                    this.showTransactionReceipt(result.data);
                } else {
                    setTimeout(() => location.reload(), 2000);
                }
            } else {
                window.bankingAPI.handleAPIError(result);
            }
            
        } catch (error) {
            console.error('Form submission failed:', error);
            window.bankingAPI.showMessage('An error occurred. Please try again.', 'error');
        } finally {
            // Restore button state
            submitButton.disabled = false;
            submitButton.textContent = originalText;
        }
    }

    // Handle logout
    async handleLogout(event) {
        event.preventDefault();
        
        try {
            const result = await window.bankingAPI.auth.logout();
            
            if (result.success) {
                window.bankingAPI.showMessage('Logged out successfully', 'success');
                setTimeout(() => {
                    window.location.href = '/login';
                }, 1000);
            } else {
                window.bankingAPI.showMessage('Logout failed. Please try again.', 'error');
            }
        } catch (error) {
            console.error('Logout failed:', error);
            // Force redirect even if logout API fails
            window.location.href = '/login';
        }
    }

    // Format amount inputs in real-time
    formatAmountInput(event) {
        const input = event.target;
        let value = input.value.replace(/[^\d.]/g, '');
        
        // Ensure only one decimal point
        const parts = value.split('.');
        if (parts.length > 2) {
            value = parts[0] + '.' + parts.slice(1).join('');
        }
        
        // Limit decimal places to 2
        if (parts[1] && parts[1].length > 2) {
            value = parts[0] + '.' + parts[1].substring(0, 2);
        }
        
        input.value = value;
        
        // Show formatted preview
        const preview = input.parentNode.querySelector('.amount-preview');
        if (preview && value) {
            preview.textContent = this.formatCurrency(parseFloat(value) || 0);
        }
    }

    // Handle account selection
    async handleAccountSelection(event) {
        const select = event.target;
        const accountId = select.value;
        
        if (accountId && select.dataset.showBalance === 'true') {
            try {
                const balanceResult = await window.bankingAPI.customer.getAccountBalance(accountId);
                
                if (balanceResult.success) {
                    const balanceDisplay = select.parentNode.querySelector('.account-balance-display');
                    if (balanceDisplay) {
                        balanceDisplay.textContent = `Available: ${this.formatCurrency(balanceResult.data.availableBalance)}`;
                        balanceDisplay.style.display = 'block';
                    }
                }
            } catch (error) {
                console.error('Failed to fetch account balance:', error);
            }
        }
    }

    // Modal management
    openModal(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.add('show');
            modal.style.display = 'block';
            document.body.classList.add('modal-open');
        }
    }

    closeModal() {
        const modals = document.querySelectorAll('.modal.show');
        modals.forEach(modal => {
            modal.classList.remove('show');
            modal.style.display = 'none';
        });
        document.body.classList.remove('modal-open');
    }

    // Show transaction receipt
    showTransactionReceipt(transactionData) {
        const receiptModal = document.getElementById('transaction-receipt-modal');
        if (receiptModal) {
            // Populate receipt data
            this.updateElement('receipt-transaction-ref', transactionData.transactionReference);
            this.updateElement('receipt-amount', this.formatCurrency(transactionData.amount));
            this.updateElement('receipt-date', this.formatDate(transactionData.createdAt));
            this.updateElement('receipt-status', transactionData.status);
            
            this.openModal('transaction-receipt-modal');
        }
    }

    // Start periodic updates for real-time data
    startPeriodicUpdates() {
        if (this.isPublicPage()) return;
        
        // Update every 30 seconds for dashboard data
        this.refreshInterval = setInterval(async () => {
            if (this.currentPage === '/customer/dashboard') {
                try {
                    const dashboardData = await window.bankingAPI.customer.getDashboard();
                    if (dashboardData.success) {
                        this.populateDashboard(dashboardData.data);
                    }
                } catch (error) {
                    console.error('Periodic update failed:', error);
                }
            }
        }, 30000);
    }

    // Utility methods
    isPublicPage() {
        const publicPages = ['/', '/login', '/register', '/about', '/contact'];
        return publicPages.includes(this.currentPage);
    }

    updateUserInterface() {
        if (!this.currentUser) return;
        
        // Update user-specific UI elements
        const userNameElements = document.querySelectorAll('[data-user="name"]');
        userNameElements.forEach(element => {
            element.textContent = this.currentUser.firstName + ' ' + this.currentUser.lastName;
        });
        
        // Show/hide role-specific elements
        const roleElements = document.querySelectorAll(`[data-role="${this.currentUser.role}"]`);
        roleElements.forEach(element => {
            element.style.display = 'block';
        });
    }

    updateElement(id, value) {
        const element = document.getElementById(id);
        if (element) {
            element.textContent = value;
        }
    }

    formatCurrency(amount) {
        return new Intl.NumberFormat('en-LK', {
            style: 'currency',
            currency: 'LKR'
        }).format(amount);
    }

    formatDate(dateString) {
        return new Date(dateString).toLocaleDateString('en-LK', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    // Cleanup on page unload
    cleanup() {
        if (this.refreshInterval) {
            clearInterval(this.refreshInterval);
        }
    }
}

// Initialize Banking App when DOM is ready
document.addEventListener('DOMContentLoaded', function() {
    window.bankingApp = new BankingApp();
});

// Cleanup on page unload
window.addEventListener('beforeunload', function() {
    if (window.bankingApp) {
        window.bankingApp.cleanup();
    }
});

// Global utility functions
window.BankingUtils = {
    formatCurrency: (amount) => new BankingApp().formatCurrency(amount),
    formatDate: (dateString) => new BankingApp().formatDate(dateString),
    
    // Copy to clipboard
    copyToClipboard: async (text) => {
        try {
            await navigator.clipboard.writeText(text);
            window.bankingAPI.showMessage('Copied to clipboard', 'success');
        } catch (error) {
            console.error('Copy failed:', error);
        }
    },
    
    // Print receipt
    printReceipt: (receiptId) => {
        const receipt = document.getElementById(receiptId);
        if (receipt) {
            window.print();
        }
    }
};
