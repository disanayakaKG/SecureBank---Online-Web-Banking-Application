// Debug script to test the bank manager limit approvals functionality
console.log('🔍 Testing Bank Manager Limit Approvals...');

// Test 1: Check if all required elements exist
const requiredElements = [
    'pendingCount', 'pendingRequestsContainer', 'loadingPending',
    'approvedCount', 'approvedRequestsContainer', 'loadingApproved',
    'rejectedCount', 'rejectedRequestsContainer', 'loadingRejected'
];

console.log('✅ Checking HTML elements...');
requiredElements.forEach(id => {
    const element = document.getElementById(id);
    console.log(`${id}: ${element ? '✅ Found' : '❌ Missing'}`);
});

// Test 2: Check if LimitApprovals class is loaded
console.log('\n✅ Checking JavaScript classes...');
console.log(`LimitApprovals class: ${typeof LimitApprovals !== 'undefined' ? '✅ Loaded' : '❌ Missing'}`);
console.log(`window.limitApprovals instance: ${window.limitApprovals ? '✅ Initialized' : '❌ Missing'}`);

// Test 3: Test API call manually
console.log('\n🌐 Testing API call...');
fetch('/api/bank-manager/settings/pending-requests')
    .then(response => {
        console.log(`API Response Status: ${response.status}`);
        return response.json();
    })
    .then(data => {
        console.log(`API Response:`, data);
        console.log(`Number of pending requests: ${data.data ? data.data.length : 'N/A'}`);
    })
    .catch(error => {
        console.error('API Error:', error);
    });

// Test 4: Try to manually call the loadPendingRequests function
console.log('\n🔄 Testing manual function call...');
if (window.limitApprovals) {
    try {
        window.limitApprovals.loadPendingRequests();
        console.log('✅ Manual loadPendingRequests() call successful');
    } catch (error) {
        console.error('❌ Manual loadPendingRequests() call failed:', error);
    }
} else {
    console.error('❌ window.limitApprovals not available');
}