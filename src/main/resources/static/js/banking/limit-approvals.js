// Limit Approvals JavaScript
class LimitApprovals {
    constructor() {
        this.currentRequest = null;
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.loadPendingRequests();
    }

    setupEventListeners() {
        // Tab change events
        document.querySelectorAll('[data-bs-toggle="tab"]').forEach(tab => {
            tab.addEventListener('shown.bs.tab', (e) => {
                const target = e.target.getAttribute('data-bs-target');
                if (target === '#approved') {
                    this.loadApprovedRequests();
                } else if (target === '#rejected') {
                    this.loadRejectedRequests();
                }
            });
        });
    }

    async loadPendingRequests() {
        try {
            this.showLoading('pending');
            
            const response = await fetch('/api/bank-manager/settings/pending-requests');
            
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            
            const result = await response.json();
            
            // Extract the data array from the response
            const requests = result.data || [];
            
            this.pendingRequestsData = requests; // Store for later use
            this.displayPendingRequests(requests);
            document.getElementById('pendingCount').textContent = requests.length;
            
        } catch (error) {
            console.error('Error loading pending requests:', error);
            this.showError('Failed to load pending requests');
            document.getElementById('pendingCount').textContent = '0';
        } finally {
            this.hideLoading('pending');
        }
    }

    async loadApprovedRequests() {
        try {
            document.getElementById('loadingApproved').style.display = 'block';
            
            const response = await fetch('/api/bank-manager/settings/approved-requests', {
                method: 'GET',
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json'
                }
            });
            
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            
            const result = await response.json();
            const requests = result.data || [];
            this.displayApprovedRequests(requests);
            document.getElementById('approvedCount').textContent = requests.length;
            
        } catch (error) {
            console.error('Error loading approved requests:', error);
            this.showError('Failed to load approved requests');
            document.getElementById('approvedCount').textContent = '0';
        } finally {
            document.getElementById('loadingApproved').style.display = 'none';
        }
    }

    async loadRejectedRequests() {
        try {
            document.getElementById('loadingRejected').style.display = 'block';
            
            const response = await fetch('/api/bank-manager/settings/rejected-requests', {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
                const result = await response.json();
                this.displayRejectedRequests(result.data || []);
            } else {
                this.showError('Failed to load rejected requests');
                this.displayRejectedRequests([]);
            }
        } catch (error) {
            console.error('Error loading rejected requests:', error);
            this.showError('Network error while loading rejected requests');
            this.displayRejectedRequests([]);
        } finally {
            document.getElementById('loadingRejected').style.display = 'none';
        }
    }

    displayPendingRequests(requests) {
        const container = document.getElementById('pendingRequestsContainer');
        document.getElementById('pendingCount').textContent = requests.length;

        if (requests.length === 0) {
            container.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-clipboard-check fa-3x text-muted mb-3"></i>
                    <h5 class="text-muted">No Pending Requests</h5>
                    <p class="text-muted">All limit requests have been processed.</p>
                </div>
            `;
            return;
        }

        const requestsHtml = requests.map(request => this.createRequestCard(request)).join('');
        container.innerHTML = requestsHtml;
    }

    displayApprovedRequests(requests) {
        const container = document.getElementById('approvedRequestsContainer');
        document.getElementById('approvedCount').textContent = requests.length;

        if (requests.length === 0) {
            container.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-check-circle fa-3x text-success mb-3"></i>
                    <h5 class="text-muted">No Approved Requests</h5>
                    <p class="text-muted">No limit requests have been approved yet.</p>
                </div>
            `;
            return;
        }

        const requestsHtml = requests.map(request => this.createApprovedCard(request)).join('');
        container.innerHTML = requestsHtml;
    }

    displayRejectedRequests(requests) {
        const container = document.getElementById('rejectedRequestsContainer');
        document.getElementById('rejectedCount').textContent = requests.length;

        if (requests.length === 0) {
            container.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-times-circle fa-3x text-danger mb-3"></i>
                    <h5 class="text-muted">No Rejected Requests</h5>
                    <p class="text-muted">No limit requests have been rejected yet.</p>
                </div>
            `;
            return;
        }

        const requestsHtml = requests.map(request => this.createRejectedCard(request)).join('');
        container.innerHTML = requestsHtml;
    }

    createRequestCard(request) {
        const requestDate = new Date(request.requestDate).toLocaleDateString();
        const dailyIncrease = request.requestedDailyLimit ? 
            (request.requestedDailyLimit - request.dailyTransactionLimit) : 0;
        const perTransactionIncrease = request.requestedPerTransactionLimit ? 
            (request.requestedPerTransactionLimit - request.perTransactionLimit) : 0;
        const monthlyIncrease = request.requestedMonthlyLimit ? 
            (request.requestedMonthlyLimit - request.monthlyTransactionLimit) : 0;

        return `
            <div class="card mb-3 request-card" data-request-id="${request.settingsId}">
                <div class="card-body">
                    <div class="row">
                        <div class="col-md-4">
                            <h6 class="card-title">
                                <i class="fas fa-user"></i> ${request.customerName}
                            </h6>
                            <p class="card-text">
                                <small class="text-muted">
                                    <i class="fas fa-envelope"></i> ${request.customerEmail}<br>
                                    <i class="fas fa-calendar"></i> Requested: ${requestDate}
                                </small>
                            </p>
                        </div>
                        <div class="col-md-5">
                            <h6>Requested Increases</h6>
                            <div class="row">
                                ${request.requestedDailyLimit ? `
                                    <div class="col-md-4">
                                        <small class="text-muted">Daily Limit:</small><br>
                                        <span class="badge bg-info">+₹${dailyIncrease.toLocaleString()}</span><br>
                                        <small>₹${request.dailyTransactionLimit.toLocaleString()} → ₹${request.requestedDailyLimit.toLocaleString()}</small>
                                    </div>
                                ` : ''}
                                ${request.requestedPerTransactionLimit ? `
                                    <div class="col-md-4">
                                        <small class="text-muted">Per Transaction:</small><br>
                                        <span class="badge bg-info">+₹${perTransactionIncrease.toLocaleString()}</span><br>
                                        <small>₹${request.perTransactionLimit.toLocaleString()} → ₹${request.requestedPerTransactionLimit.toLocaleString()}</small>
                                    </div>
                                ` : ''}
                                ${request.requestedMonthlyLimit ? `
                                    <div class="col-md-4">
                                        <small class="text-muted">Monthly Limit:</small><br>
                                        <span class="badge bg-info">+₹${monthlyIncrease.toLocaleString()}</span><br>
                                        <small>₹${request.monthlyTransactionLimit.toLocaleString()} → ₹${request.requestedMonthlyLimit.toLocaleString()}</small>
                                    </div>
                                ` : ''}
                            </div>
                        </div>
                        <div class="col-md-3 text-end">
                            <div class="btn-group" role="group">
                                <button class="btn btn-success btn-sm" onclick="approveRequest(${request.settingsId})">
                                    <i class="fas fa-check"></i> Approve
                                </button>
                                <button class="btn btn-danger btn-sm" onclick="rejectRequest(${request.settingsId})">
                                    <i class="fas fa-times"></i> Reject
                                </button>
                                <button class="btn btn-outline-primary btn-sm" onclick="viewRequestDetails(${request.settingsId})">
                                    <i class="fas fa-eye"></i> Details
                                </button>
                            </div>
                            <div class="mt-2">
                                <span class="badge bg-warning">
                                    <i class="fas fa-clock"></i> Pending
                                </span>
                            </div>
                        </div>
                    </div>
                    <div class="row mt-2">
                        <div class="col-12">
                            <small class="text-muted">
                                <strong>Reason:</strong> ${request.requestReason.length > 100 ? 
                                    request.requestReason.substring(0, 100) + '...' : 
                                    request.requestReason}
                            </small>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    createApprovedCard(request) {
        const requestDate = new Date(request.requestDate).toLocaleDateString();
        const approvalDate = new Date(request.approvalDate).toLocaleDateString();
        
        return `
            <div class="card mb-3">
                <div class="card-body">
                    <div class="row">
                        <div class="col-md-4">
                            <h6 class="card-title">
                                <i class="fas fa-user"></i> ${request.customerName}
                            </h6>
                            <p class="card-text">
                                <small class="text-muted">
                                    <i class="fas fa-envelope"></i> ${request.customerEmail}<br>
                                    <i class="fas fa-calendar"></i> Requested: ${requestDate}<br>
                                    <i class="fas fa-check"></i> Approved: ${approvalDate}
                                </small>
                            </p>
                        </div>
                        <div class="col-md-6">
                            <h6>Applied Limits</h6>
                            <div class="row">
                                <div class="col-md-4">
                                    <small class="text-muted">Daily Limit:</small><br>
                                    <strong>₹${request.dailyTransactionLimit?.toLocaleString()}</strong>
                                </div>
                                <div class="col-md-4">
                                    <small class="text-muted">Per Transaction:</small><br>
                                    <strong>₹${request.perTransactionLimit?.toLocaleString()}</strong>
                                </div>
                                <div class="col-md-4">
                                    <small class="text-muted">Monthly Limit:</small><br>
                                    <strong>₹${request.monthlyTransactionLimit?.toLocaleString()}</strong>
                                </div>
                            </div>
                            ${request.approvalComments ? `
                                <div class="mt-2">
                                    <small class="text-muted"><strong>Comments:</strong> ${request.approvalComments}</small>
                                </div>
                            ` : ''}
                        </div>
                        <div class="col-md-2 text-end">
                            <span class="badge bg-success mb-2">Approved</span><br>
                            <small class="text-muted">by ${request.approvedByName}</small>
                        </div>
                    </div>
                    ${request.requestReason ? `
                        <div class="row mt-2">
                            <div class="col-12">
                                <small class="text-muted">
                                    <strong>Original Reason:</strong> ${request.requestReason.length > 100 ? 
                                        request.requestReason.substring(0, 100) + '...' : 
                                        request.requestReason}
                                </small>
                            </div>
                        </div>
                    ` : ''}
                </div>
            </div>
        `;
    }

    createRejectedCard(request) {
        const requestDate = new Date(request.requestDate).toLocaleDateString();
        const rejectionDate = new Date(request.approvalDate).toLocaleDateString();
        
        return `
            <div class="card mb-3">
                <div class="card-body">
                    <div class="row">
                        <div class="col-md-4">
                            <h6 class="card-title">
                                <i class="fas fa-user"></i> ${request.customerName}
                            </h6>
                            <p class="card-text">
                                <small class="text-muted">
                                    <i class="fas fa-envelope"></i> ${request.customerEmail}<br>
                                    <i class="fas fa-calendar"></i> Requested: ${requestDate}<br>
                                    <i class="fas fa-times"></i> Rejected: ${rejectionDate}
                                </small>
                            </p>
                        </div>
                        <div class="col-md-6">
                            <h6>Requested Limits (Not Applied)</h6>
                            <div class="row">
                                ${request.requestedDailyLimit ? `
                                    <div class="col-md-4">
                                        <small class="text-muted">Daily Limit:</small><br>
                                        <span class="text-decoration-line-through">₹${request.requestedDailyLimit.toLocaleString()}</span>
                                    </div>
                                ` : ''}
                                ${request.requestedPerTransactionLimit ? `
                                    <div class="col-md-4">
                                        <small class="text-muted">Per Transaction:</small><br>
                                        <span class="text-decoration-line-through">₹${request.requestedPerTransactionLimit.toLocaleString()}</span>
                                    </div>
                                ` : ''}
                                ${request.requestedMonthlyLimit ? `
                                    <div class="col-md-4">
                                        <small class="text-muted">Monthly Limit:</small><br>
                                        <span class="text-decoration-line-through">₹${request.requestedMonthlyLimit.toLocaleString()}</span>
                                    </div>
                                ` : ''}
                            </div>
                            ${request.approvalComments ? `
                                <div class="mt-2">
                                    <small class="text-muted"><strong>Rejection Reason:</strong> ${request.approvalComments}</small>
                                </div>
                            ` : ''}
                        </div>
                        <div class="col-md-2 text-end">
                            <span class="badge bg-danger mb-2">Rejected</span><br>
                            <small class="text-muted">by ${request.approvedByName}</small>
                        </div>
                    </div>
                    ${request.requestReason ? `
                        <div class="row mt-2">
                            <div class="col-12">
                                <small class="text-muted">
                                    <strong>Original Reason:</strong> ${request.requestReason.length > 100 ? 
                                        request.requestReason.substring(0, 100) + '...' : 
                                        request.requestReason}
                                </small>
                            </div>
                        </div>
                    ` : ''}
                </div>
            </div>
        `;
    }

    async viewRequestDetails(settingsId) {
        try {
            // First, try to get the request from pending requests data
            let request = null;
            if (this.pendingRequestsData) {
                request = this.pendingRequestsData.find(r => r.settingsId == settingsId);
            }

            if (!request) {
                // If not found, try to fetch from API
                const response = await fetch(`/api/bank-manager/settings/pending-requests`);
                if (response.ok) {
                    const data = await response.json();
                    request = data.find(r => r.settingsId == settingsId);
                }
            }

            if (!request) {
                this.showError('Request not found');
                return;
            }

            this.currentRequest = { settingsId, ...request };

            // Populate modal with request details
            document.getElementById('modalCustomerName').textContent = request.customerName || '-';
            document.getElementById('modalCustomerEmail').textContent = request.customerEmail || '-';
            document.getElementById('modalRequestDate').textContent = new Date(request.requestDate).toLocaleDateString() || '-';
            
            // Clear previous comments
            document.getElementById('modalComments').value = '';
            
            // Show modal
            const modal = new bootstrap.Modal(document.getElementById('requestModal'));
            modal.show();
        } catch (error) {
            console.error('Error loading request details:', error);
            this.showError('Failed to load request details');
        }
    }

    async approveRequest() {
        if (!this.currentRequest) return;

        const comments = document.getElementById('modalComments').value.trim();
        if (!comments) {
            this.showError('Please provide comments for the approval.');
            return;
        }

        try {
            const response = await fetch(`/api/bank-manager/settings/approve/${this.currentRequest.settingsId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    comments: comments
                })
            });

            const result = await response.json();

            if (response.ok && result.success) {
                this.showSuccess('Request approved successfully!');
                bootstrap.Modal.getInstance(document.getElementById('requestModal')).hide();
                this.refreshAllTabs();
            } else {
                this.showError(result.errorDetails || 'Failed to approve request');
            }
        } catch (error) {
            console.error('Error approving request:', error);
            this.showError('Network error. Please try again.');
        }
    }

    async rejectRequest() {
        if (!this.currentRequest) return;

        const comments = document.getElementById('modalComments').value.trim();
        if (!comments) {
            this.showError('Please provide a reason for rejection.');
            return;
        }

        try {
            const response = await fetch(`/api/bank-manager/settings/reject/${this.currentRequest.settingsId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    reason: comments
                })
            });

            const result = await response.json();

            if (response.ok && result.success) {
                this.showSuccess('Request rejected successfully!');
                bootstrap.Modal.getInstance(document.getElementById('requestModal')).hide();
                this.refreshAllTabs();
            } else {
                this.showError(result.errorDetails || 'Failed to reject request');
            }
        } catch (error) {
            console.error('Error rejecting request:', error);
            this.showError('Network error. Please try again.');
        }
    }

    refreshPendingRequests() {
        this.loadPendingRequests();
    }

    refreshAllTabs() {
        this.loadPendingRequests();
        // Only refresh visible tabs to avoid unnecessary API calls
        const activeTab = document.querySelector('.tab-pane.active');
        if (activeTab?.id === 'approved') {
            this.loadApprovedRequests();
        } else if (activeTab?.id === 'rejected') {
            this.loadRejectedRequests();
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

    showLoading(type) {
        const loadingElement = document.getElementById(`loading${type.charAt(0).toUpperCase() + type.slice(1)}`);
        if (loadingElement) {
            loadingElement.style.display = 'block';
        }
    }

    hideLoading(type) {
        const loadingElement = document.getElementById(`loading${type.charAt(0).toUpperCase() + type.slice(1)}`);
        if (loadingElement) {
            loadingElement.style.display = 'none';
        }
    }
}

// Initialize the limit approvals system when the page loads
document.addEventListener('DOMContentLoaded', function() {
    try {
        window.limitApprovals = new LimitApprovals();
    } catch (error) {
        console.error('Failed to initialize LimitApprovals:', error);
    }
});

// Global functions for onclick handlers
function approveRequest(settingsId) {
    if (window.limitApprovals) {
        // Set the current request and show modal for approval
        window.limitApprovals.viewRequestDetails(settingsId);
    }
}

function rejectRequest(settingsId) {
    if (window.limitApprovals) {
        // Set the current request and show modal for rejection
        window.limitApprovals.viewRequestDetails(settingsId);
    }
}

function viewRequestDetails(settingsId) {
    if (window.limitApprovals) {
        window.limitApprovals.viewRequestDetails(settingsId);
    }
}

function refreshPendingRequests() {
    if (window.limitApprovals) {
        window.limitApprovals.refreshPendingRequests();
    }
}