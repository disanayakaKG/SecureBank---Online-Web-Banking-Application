<%-- filepath: /Users/dev/Documents/GitHub/online-web-bank/src/main/webapp/WEB-INF/views/auth/login.jsp --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Sri Lanka Online Banking</title>
    
    <!-- Prevent favicon 404 errors -->
    <link rel="icon" type="image/x-icon" href="${pageContext.request.contextPath}/favicon.ico">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/favicon.ico">
    <!-- Fallback to prevent requests -->
    <link rel="icon" href="data:,">
    
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { 
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; 
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); 
            min-height: 100vh; 
            display: flex; 
            align-items: center; 
            justify-content: center; 
        }
        .login-container { 
            background: white; 
            padding: 40px; 
            border-radius: 15px; 
            box-shadow: 0 15px 35px rgba(0,0,0,0.1); 
            max-width: 450px; 
            width: 90%; 
        }
        .logo { text-align: center; margin-bottom: 30px; }
        .logo h1 { color: #1e40af; font-size: 2rem; margin-bottom: 10px; }
        .demo-accounts { 
            background: #f3f4f6; 
            padding: 20px; 
            border-radius: 10px; 
            margin-bottom: 25px; 
        }
        .demo-account { 
            margin: 8px 0; 
            padding: 8px; 
            background: white; 
            border-radius: 6px; 
            cursor: pointer; 
        }
        .demo-account:hover { background: #e5e7eb; }
        .form-group { margin-bottom: 20px; }
        .form-label { 
            display: block; 
            margin-bottom: 8px; 
            font-weight: 600; 
            color: #374151; 
        }
        .form-control { 
            width: 100%; 
            padding: 12px 16px; 
            border: 2px solid #e5e7eb; 
            border-radius: 8px; 
            font-size: 16px; 
        }
        .form-control:focus { 
            outline: none; 
            border-color: #3b82f6; 
        }
        .btn { 
            width: 100%; 
            padding: 12px; 
            background: #1e40af; 
            color: white; 
            border: none; 
            border-radius: 8px; 
            font-size: 16px; 
            cursor: pointer; 
        }
        .btn:hover { background: #1e3a8a; }
        .btn:disabled { opacity: 0.6; cursor: not-allowed; }
        .alert { 
            padding: 12px; 
            margin-bottom: 20px; 
            border-radius: 8px; 
        }
        .alert-danger { background: #fee; color: #c33; }
        .alert-success { background: #efe; color: #3c3; }
    </style>
</head>
<body>
    <div class="login-container">
        
        <div class="logo">
            <h1>🏦 Sri Lanka Banking</h1>
            <p>Secure Online Banking System</p>
        </div>
        
        <div class="demo-accounts">
            <h4>🚀 Demo Login - Click to Auto-Fill</h4>
            <div class="demo-account" onclick="fillDemo('customer@bank.lk', 'password123')">
                <strong>👤 Customer:</strong> customer@bank.lk / password123
            </div>
            <div class="demo-account" onclick="fillDemo('cashier@bank.lk', 'password123')">
                <strong>🏪 Cashier:</strong> cashier@bank.lk / password123
            </div>
            <div class="demo-account" onclick="fillDemo('manager@bank.lk', 'password123')">
                <strong>👔 Manager:</strong> manager@bank.lk / password123
            </div>
            <div class="demo-account" onclick="fillDemo('admin@bank.lk', 'password123')">
                <strong>⚙️ Admin:</strong> admin@bank.lk / password123
            </div>
        </div>
        
        <form id="loginForm" onsubmit="return handleLogin(event)">
            <div class="form-group">
                <label class="form-label">📧 Email Address</label>
                <input type="email" id="email" name="email" class="form-control" placeholder="Enter your email" required>
            </div>
            
            <div class="form-group">
                <label class="form-label">🔒 Password</label>
                <input type="password" id="password" name="password" class="form-control" placeholder="Enter your password" required>
            </div>
            
            <button type="submit" class="btn">
                🚀 Sign In to Banking
            </button>
        </form>
        
        <div style="text-align: center; margin-top: 20px;">
            <p style="font-size: 0.875rem; color: #6b7280;">
                🔐 Protected by 256-bit SSL encryption
            </p>
            <p style="font-size: 0.75rem; color: #9ca3af; margin-top: 10px;">
                Sri Lanka Online Banking System v1.0
            </p>
        </div>
        
    </div>

    <script>
        // Fill demo credentials
        function fillDemo(email, password) {
            document.getElementById('email').value = email;
            document.getElementById('password').value = password;
        }

        // Handle login form submission
        async function handleLogin(event) {
            event.preventDefault();
            
            const formData = new FormData(event.target);
            const loginData = {
                email: formData.get('email'),
                password: formData.get('password'),
                rememberMe: false
            };
            
            const button = event.target.querySelector('button[type="submit"]');
            const originalText = button.textContent;
            
            try {
                // Show loading
                button.disabled = true;
                button.textContent = '⏳ Signing in...';
                
                const response = await fetch('/api/auth/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(loginData)
                });
                
                const result = await response.json();
                
                if (result.success) {
                    // Show success message
                    showMessage('✅ Login successful! Redirecting to your dashboard...', 'success');
                    
                    // Redirect based on role
                    const role = result.data.role;
                    let redirectUrl = '/customer/dashboard';
                    
                    switch(role) {
                        case 'CUSTOMER':
                            redirectUrl = '/customer/dashboard';
                            break;
                        case 'CASHIER':
                            redirectUrl = '/cashier/dashboard';
                            break;
                        case 'LOAN_MANAGER':
                            redirectUrl = '/loan-officer/dashboard';
                            break;
                        case 'BANK_MANAGER':
                            redirectUrl = '/manager/dashboard';
                            break;
                        case 'CUSTOMER_SUPPORT':
                            redirectUrl = '/support/dashboard';
                            break;
                        case 'IT_PERSONNEL':
                            redirectUrl = '/admin/dashboard';
                            break;
                    }
                    
                    setTimeout(() => {
                        window.location.href = redirectUrl;
                    }, 2000);
                    
                } else {
                    showMessage('❌ ' + (result.message || 'Login failed. Please check your credentials.'), 'error');
                }
            } catch (error) {
                console.error('Login error:', error);
                showMessage('❌ Connection error. Please check your internet connection and try again.', 'error');
            } finally {
                // Restore button
                button.disabled = false;
                button.textContent = originalText;
            }
            
            return false;
        }
        
        function showMessage(message, type) {
            // Remove existing alerts
            const existingAlerts = document.querySelectorAll('.alert');
            existingAlerts.forEach(alert => alert.remove());
            
            // Create new alert
            const alertDiv = document.createElement('div');
            alertDiv.className = 'alert alert-' + type;
            alertDiv.innerHTML = message;
            
            const form = document.getElementById('loginForm');
            form.parentNode.insertBefore(alertDiv, form);
            
            // Auto-remove success messages
            if (type === 'success') {
                setTimeout(() => {
                    if (alertDiv.parentNode) {
                        alertDiv.remove();
                    }
                }, 5000);
            }
        }
        
        // Auto-focus email field
        document.addEventListener('DOMContentLoaded', function() {
            document.getElementById('email').focus();
        });
    </script>
</body>
</html>