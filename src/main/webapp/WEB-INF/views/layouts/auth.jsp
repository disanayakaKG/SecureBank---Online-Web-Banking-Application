<%-- filepath: /Users/dev/Documents/GitHub/online-web-bank/src/main/webapp/WEB-INF/views/layouts/auth.jsp --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} - Sri Lanka Online Banking</title>
    
    <!-- CSS Dependencies -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/banking/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/forms.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/cards.css">
    
    <!-- Favicon -->
    <link rel="icon" type="image/x-icon" href="${pageContext.request.contextPath}/images/favicon.ico">
    
    <!-- Meta tags for SEO -->
    <meta name="description" content="Secure Online Banking for Sri Lanka - Login or Register">
    <meta name="keywords" content="online banking, sri lanka, secure banking, internet banking">
    <meta name="robots" content="noindex, nofollow">
    
    <!-- Security headers -->
    <meta http-equiv="X-Content-Type-Options" content="nosniff">
    <meta http-equiv="X-Frame-Options" content="DENY">
    <meta http-equiv="X-XSS-Protection" content="1; mode=block">
</head>
<body class="auth-body">
    
    <!-- Authentication Header -->
    <header class="auth-header">
        <div class="container">
            <div class="auth-brand">
                <img src="${pageContext.request.contextPath}/images/logo-light.svg" 
                     alt="Sri Lanka Online Banking" 
                     class="brand-logo">
                <h1 class="brand-title">Sri Lanka Online Banking</h1>
            </div>
            <div class="auth-help">
                <a href="${pageContext.request.contextPath}/help" class="help-link">
                    <i class="icon-help"></i> Need Help?
                </a>
            </div>
        </div>
    </header>

    <!-- Main Content Area -->
    <main class="auth-main">
        <div class="auth-container">
            
            <!-- Background Elements -->
            <div class="auth-background">
                <div class="bg-pattern"></div>
                <div class="bg-gradient"></div>
            </div>
            
            <!-- Content Wrapper -->
            <div class="auth-content">
                
                <!-- Left Side - Welcome Content -->
                <div class="auth-welcome">
                    <div class="welcome-content">
                        <h2 class="welcome-title">Welcome to Secure Banking</h2>
                        <p class="welcome-description">
                            Experience modern banking with advanced security features designed for Sri Lankan customers.
                        </p>
                        <div class="welcome-features">
                            <div class="feature-item">
                                <i class="icon-shield"></i>
                                <span>256-bit SSL Encryption</span>
                            </div>
                            <div class="feature-item">
                                <i class="icon-clock"></i>
                                <span>24/7 Online Access</span>
                            </div>
                            <div class="feature-item">
                                <i class="icon-mobile"></i>
                                <span>Mobile Banking Ready</span>
                            </div>
                            <div class="feature-item">
                                <i class="icon-support"></i>
                                <span>Local Customer Support</span>
                            </div>
                        </div>
                    </div>
                </div>
                
                <!-- Right Side - Form Content -->
                <div class="auth-form-section">
                    <div class="form-wrapper">
                        
                        <!-- Dynamic Page Content -->
                        <jsp:include page="${contentPage}" />
                        
                    </div>
                </div>
                
            </div>
        </div>
    </main>

    <!-- Authentication Footer -->
    <footer class="auth-footer">
        <div class="container">
            <div class="footer-content">
                <div class="footer-links">
                    <a href="${pageContext.request.contextPath}/privacy">Privacy Policy</a>
                    <a href="${pageContext.request.contextPath}/terms">Terms of Service</a>
                    <a href="${pageContext.request.contextPath}/security">Security</a>
                    <a href="${pageContext.request.contextPath}/contact">Contact Us</a>
                </div>
                <div class="footer-info">
                    <p>&copy; 2025 Sri Lanka Online Banking. All rights reserved.</p>
                    <p class="security-notice">
                        <i class="icon-lock"></i>
                        Your connection is secure and encrypted
                    </p>
                </div>
            </div>
        </div>
    </footer>

    <!-- JavaScript Dependencies -->
    <script src="${pageContext.request.contextPath}/js/banking/validation.js"></script>
    <script src="${pageContext.request.contextPath}/js/banking/api.js"></script>
    <script src="${pageContext.request.contextPath}/js/banking/main.js"></script>
    
    <!-- Page-specific JavaScript -->
    <c:if test="${not empty pageScript}">
        <script src="${pageContext.request.contextPath}/js/banking/${pageScript}.js"></script>
    </c:if>
    
    <!-- Initialize page-specific features -->
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            // Auto-focus first input
            const firstInput = document.querySelector('input:not([type="hidden"])');
            if (firstInput) {
                firstInput.focus();
            }
            
            // Initialize form validation for auth forms
            const authForm = document.querySelector('form[data-validate]');
            if (authForm) {
                window.bankingValidator.attachRealTimeValidation(authForm.id);
            }
            
            // Handle browser back button for security
            if (window.history && window.history.pushState) {
                window.history.pushState('forward', null, '');
                window.addEventListener('popstate', function() {
                    window.history.pushState('forward', null, '');
                });
            }
        });
    </script>
    
</body>
</html>