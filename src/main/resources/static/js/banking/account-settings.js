// Account Settings JavaScript
class AccountSettings {
    constructor() {
        this.currentSettings = null;
        this.init();
    }

    init() {
        this.loadCurrentSettings();
        this.setupEventListeners();
    }

    setupEventListeners() {
        // Settings navigation
        document.querySelectorAll('.list-group-item-action').forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                const section = e.currentTarget.getAttribute('href').substring(1);
                this.showSection(section);
            });
        });

        // Limit request form
        document.getElementById('requestLimitForm').addEventListener('submit', (e) => {
            e.preventDefault();
            this.submitLimitRequest();
        });

        // Notification form
        document.getElementById('notificationForm').addEventListener('submit', (e) => {
            e.preventDefault();
            this.updateNotificationPreferences();
        });

        // Security form
        document.getElementById('securityForm').addEventListener('submit', (e) => {
            e.preventDefault();
            this.updateSecuritySettings();
        });
    }

    showSection(sectionName) {
        // Update navigation
        document.querySelectorAll('.list-group-item-action').forEach(item => {
            item.classList.remove('active');
        });
        document.querySelector(`[href="#${sectionName}"]`).classList.add('active');

        // Show/hide sections
        document.querySelectorAll('.settings-section').forEach(section => {
            section.classList.add('d-none');
        });
        document.getElementById(`${sectionName}-section`).classList.remove('d-none');
    }

    async loadCurrentSettings() {
        try {
            const response = await fetch('/api/customer/settings', {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
                this.currentSettings = await response.json();
                this.updateUI();
            } else {
                console.error('Failed to load settings');
                this.loadDefaultSettings();
            }
        } catch (error) {
            console.error('Error loading settings:', error);
            this.loadDefaultSettings();
        }
    }

    loadDefaultSettings() {
        this.currentSettings = {
            data: {
                dailyTransactionLimit: 100000,
                perTransactionLimit: 50000,
                monthlyTransactionLimit: 1000000,
                dailyUsage: 0,
                requestStatus: 'NONE',
                smsNotifications: true,
                emailNotifications: true,
                transactionAlerts: true,
                twoFactorEnabled: false,
                autoLogoutMinutes: 30
            }
        };
        this.updateUI();
    }

    updateUI() {
        const settings = this.currentSettings.data;

        // Update current limits display
        document.getElementById('currentDailyLimit').textContent = 
            `LKR ${this.formatCurrency(settings.dailyTransactionLimit)}`;
        document.getElementById('currentPerTransactionLimit').textContent = 
            `LKR ${this.formatCurrency(settings.perTransactionLimit)}`;
        document.getElementById('currentMonthlyLimit').textContent = 
            `LKR ${this.formatCurrency(settings.monthlyTransactionLimit)}`;
        document.getElementById('dailyUsage').textContent = 
            `LKR ${this.formatCurrency(settings.dailyUsage || 0)}`;

        // Update request status
        this.updateRequestStatus(settings);

        // Update notification preferences
        document.getElementById('smsNotifications').checked = settings.smsNotifications;
        document.getElementById('emailNotifications').checked = settings.emailNotifications;
        document.getElementById('transactionAlerts').checked = settings.transactionAlerts;

        // Update security settings
        document.getElementById('twoFactorEnabled').checked = settings.twoFactorEnabled;
        document.getElementById('autoLogoutMinutes').value = settings.autoLogoutMinutes;
    }

    updateRequestStatus(settings) {
        const alertElement = document.getElementById('requestStatusAlert');
        const textElement = document.getElementById('requestStatusText');
        const formElement = document.getElementById('limitRequestForm');

        if (settings.requestStatus === 'PENDING') {
            alertElement.classList.remove('d-none', 'alert-info', 'alert-success', 'alert-danger');
            alertElement.classList.add('alert-warning');
            textElement.innerHTML = `
                <strong>Pending Approval:</strong> Your limit increase request is being reviewed by the bank manager.
                <br><small>Requested on: ${new Date(settings.requestDate).toLocaleDateString()}</small>
            `;
            formElement.style.display = 'none';
        } else if (settings.requestStatus === 'APPROVED') {
            alertElement.classList.remove('d-none', 'alert-info', 'alert-warning', 'alert-danger');
            alertElement.classList.add('alert-success');
            textElement.innerHTML = `
                <strong>Request Approved:</strong> Your new limits are now active.
                <br><small>Approved on: ${new Date(settings.approvalDate).toLocaleDateString()}</small>
                <br><small class="text-muted">You can submit a new request if you need further limit increases.</small>
            `;
            formElement.style.display = 'block';
        } else if (settings.requestStatus === 'REJECTED') {
            alertElement.classList.remove('d-none', 'alert-info', 'alert-warning', 'alert-success');
            alertElement.classList.add('alert-danger');
            textElement.innerHTML = `
                <strong>Request Rejected:</strong> ${settings.approvalComments || 'Your request was not approved.'}
                <br><small>You can submit a new request.</small>
            `;
            formElement.style.display = 'block';
        } else {
            alertElement.classList.add('d-none');
            formElement.style.display = 'block';
        }
    }

    async submitLimitRequest() {
        const dailyLimit = document.getElementById('requestedDailyLimit').value;
        const perTransactionLimit = document.getElementById('requestedPerTransactionLimit').value;
        const monthlyLimit = document.getElementById('requestedMonthlyLimit').value;
        const reason = document.getElementById('requestReason').value;

        // Validation
        if (!reason || reason.length < 10) {
            this.showError('Please provide a detailed reason (minimum 10 characters).');
            return;
        }

        if (!dailyLimit && !perTransactionLimit && !monthlyLimit) {
            this.showError('Please specify at least one limit to increase.');
            return;
        }

        const requestData = {
            requestReason: reason
        };

        if (dailyLimit) requestData.requestedDailyLimit = parseFloat(dailyLimit);
        if (perTransactionLimit) requestData.requestedPerTransactionLimit = parseFloat(perTransactionLimit);
        if (monthlyLimit) requestData.requestedMonthlyLimit = parseFloat(monthlyLimit);

        try {
            const response = await fetch('/api/customer/settings/request-limit-update', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(requestData)
            });

            const result = await response.json();

            if (response.ok && result.success) {
                this.showSuccess('Limit increase request submitted successfully! You will be notified once reviewed.');
                document.getElementById('requestLimitForm').reset();
                this.loadCurrentSettings(); // Refresh to show pending status
            } else {
                this.showError(result.errorDetails || 'Failed to submit request. Please try again.');
            }
        } catch (error) {
            console.error('Error submitting request:', error);
            this.showError('Network error. Please check your connection and try again.');
        }
    }

    async updateNotificationPreferences() {
        const sms = document.getElementById('smsNotifications').checked;
        const email = document.getElementById('emailNotifications').checked;
        const alerts = document.getElementById('transactionAlerts').checked;

        try {
            const response = await fetch('/api/customer/settings/notifications', {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    smsNotifications: sms,
                    emailNotifications: email,
                    transactionAlerts: alerts
                })
            });

            const result = await response.json();

            if (response.ok && result.success) {
                this.showSuccess('Notification preferences updated successfully!');
            } else {
                this.showError(result.errorDetails || 'Failed to update preferences.');
            }
        } catch (error) {
            console.error('Error updating preferences:', error);
            this.showError('Network error. Please try again.');
        }
    }

    async updateSecuritySettings() {
        const twoFactor = document.getElementById('twoFactorEnabled').checked;
        const autoLogout = parseInt(document.getElementById('autoLogoutMinutes').value);

        try {
            const response = await fetch('/api/customer/settings/security', {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    twoFactorEnabled: twoFactor,
                    autoLogoutMinutes: autoLogout
                })
            });

            const result = await response.json();

            if (response.ok && result.success) {
                this.showSuccess('Security settings updated successfully!');
            } else {
                this.showError(result.errorDetails || 'Failed to update security settings.');
            }
        } catch (error) {
            console.error('Error updating security settings:', error);
            this.showError('Network error. Please try again.');
        }
    }

    formatCurrency(amount) {
        return new Intl.NumberFormat('en-LK').format(amount);
    }

    showSuccess(message) {
        document.getElementById('successMessage').textContent = message;
        const modal = new bootstrap.Modal(document.getElementById('successModal'));
        modal.show();
    }

    showError(message) {
        document.getElementById('errorMessage').textContent = message;
        const modal = new bootstrap.Modal(document.getElementById('errorModal'));
        modal.show();
    }
}

// Global function for section navigation (called from HTML)
function showSection(sectionName) {
    if (window.accountSettings) {
        window.accountSettings.showSection(sectionName);
    }
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.accountSettings = new AccountSettings();
});