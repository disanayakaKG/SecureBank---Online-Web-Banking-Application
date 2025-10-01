// HTML Element Validation Script for Bank Manager Limit Approvals Page
// This script checks if all required elements for the JavaScript functionality are present

const REQUIRED_ELEMENTS = {
    // Tab navigation elements
    'pendingCount': 'Badge showing pending request count',
    'approvedCount': 'Badge showing approved request count', 
    'rejectedCount': 'Badge showing rejected request count',
    
    // Loading indicators
    'loadingPending': 'Loading spinner for pending requests',
    'loadingApproved': 'Loading spinner for approved requests',
    'loadingRejected': 'Loading spinner for rejected requests',
    
    // Content containers
    'pendingRequestsContainer': 'Container for pending requests list',
    'approvedRequestsContainer': 'Container for approved requests list',
    'rejectedRequestsContainer': 'Container for rejected requests list',
    
    // Modal elements
    'requestModal': 'Main request details modal',
    'modalCustomerName': 'Customer name field in modal',
    'modalCustomerEmail': 'Customer email field in modal',
    'modalRequestDate': 'Request date field in modal',
    'modalComments': 'Comments textarea in modal',
    
    // Notification modals
    'successModal': 'Success notification modal',
    'errorModal': 'Error notification modal',
    'successMessage': 'Success message text',
    'errorMessage': 'Error message text'
};

function validateHtmlStructure() {
    console.log('🔍 Validating HTML structure for Bank Manager Limit Approvals...');
    
    let allValid = true;
    const results = {};
    
    // Check each required element
    Object.entries(REQUIRED_ELEMENTS).forEach(([elementId, description]) => {
        const element = document.getElementById(elementId);
        const isPresent = element !== null;
        
        results[elementId] = {
            present: isPresent,
            description: description,
            element: element
        };
        
        if (!isPresent) {
            allValid = false;
            console.error(`❌ Missing element: ${elementId} (${description})`);
        } else {
            console.log(`✅ Found element: ${elementId}`);
        }
    });
    
    // Check for Bootstrap tab functionality
    const tabElements = document.querySelectorAll('[data-bs-toggle="tab"]');
    console.log(`📑 Found ${tabElements.length} tab elements`);
    
    // Check for onclick handlers in the HTML
    const refreshButton = document.querySelector('[onclick="refreshPendingRequests()"]');
    const approveButtons = document.querySelectorAll('[onclick*="approveRequest"]');
    const rejectButtons = document.querySelectorAll('[onclick*="rejectRequest"]');
    
    console.log(`🔄 Refresh button: ${refreshButton ? 'Found' : 'Missing'}`);
    console.log(`✅ Approve buttons: ${approveButtons.length} found`);
    console.log(`❌ Reject buttons: ${rejectButtons.length} found`);
    
    // Summary
    const missingCount = Object.values(results).filter(r => !r.present).length;
    const totalCount = Object.keys(REQUIRED_ELEMENTS).length;
    
    console.log(`\n📊 VALIDATION SUMMARY:`);
    console.log(`   Total elements required: ${totalCount}`);
    console.log(`   Elements found: ${totalCount - missingCount}`);
    console.log(`   Elements missing: ${missingCount}`);
    console.log(`   Overall status: ${allValid ? '✅ PASSED' : '❌ FAILED'}`);
    
    return {
        valid: allValid,
        results: results,
        summary: {
            total: totalCount,
            found: totalCount - missingCount,
            missing: missingCount
        }
    };
}

// Auto-run validation when DOM is loaded
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', validateHtmlStructure);
} else {
    validateHtmlStructure();
}

// Export for manual testing
window.validateHtmlStructure = validateHtmlStructure;