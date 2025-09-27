<%-- filepath: /Users/dev/Documents/GitHub/online-web-bank/src/main/webapp/WEB-INF/views/customer/dashboard.jsp --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Customer Dashboard - Sri Lanka Banking</title>
    <link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'><text y='.9em' font-size='90'>🏦</text></svg>">
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }
        .header { background: #1e40af; color: white; padding: 20px; margin-bottom: 20px; border-radius: 8px; }
        .dashboard-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 20px; }
        .card { background: white; border: 1px solid #ddd; border-radius: 8px; padding: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        .card h3 { color: #1e40af; margin-bottom: 15px; }
        .btn { background: #1e40af; color: white; padding: 10px 20px; border: none; border-radius: 5px; cursor: pointer; margin: 5px; }
        .btn:hover { background: #1e3a8a; }
    </style>
</head>
<body>
    <div class="header">
        <h1>🏦 Customer Dashboard</h1>
        <p>Welcome to Sri Lanka Online Banking System</p>
        <button class="btn" onclick="logout()" style="float: right;">Logout</button>
    </div>
    
    <div class="dashboard-grid">
        <div class="card">
            <h3>💰 Account Balance</h3>
            <p>Loading your account information...</p>
            <div id="account-balance">LKR 0.00</div>
        </div>
        
        <div class="card">
            <h3>📊 Recent Transactions</h3>
            <div id="recent-transactions">Loading transactions...</div>
        </div>
        
        <div class="card">
            <h3>💸 Quick Transfer</h3>
            <p>Transfer money to your beneficiaries</p>
            <button class="btn" onclick="location.href='/customer/transfer'">Transfer Money</button>
        </div>
        
        <div class="card">
            <h3>📄 Loan Applications</h3>
            <p>Manage your loan applications</p>
            <button class="btn" onclick="location.href='/customer/loans'">View Loans</button>
        </div>

        <div class="card">
            <h3>👤 Profile Management</h3>
            <p>Update your profile information</p>
            <button class="btn" onclick="location.href='/customer/profile'">Edit Profile</button>
        </div>

        <div class="card">
            <h3>🎧 Customer Support</h3>
            <p>Get help with your banking needs</p>
            <button class="btn" onclick="location.href='/customer/support'">Contact Support</button>
        </div>
    </div>
    
    <script>
        async function logout() {
            try {
                await fetch('/api/auth/logout', { method: 'POST' });
                alert('Logged out successfully!');
                window.location.href = '/login';
            } catch (error) {
                console.error('Logout error:', error);
                window.location.href = '/login';
            }
        }
        
        // Load dashboard data when page loads
        document.addEventListener('DOMContentLoaded', function() {
            console.log('Customer Dashboard loaded successfully - No favicon errors!');
        });
    </script>
</body>
</html>