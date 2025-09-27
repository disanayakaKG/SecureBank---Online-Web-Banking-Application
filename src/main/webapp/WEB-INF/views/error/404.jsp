<%-- filepath: /Users/dev/Documents/GitHub/online-web-bank/src/main/webapp/WEB-INF/views/error/404.jsp --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Page Not Found - Sri Lanka Online Banking</title>
    <style>
        body { font-family: Arial, sans-serif; text-align: center; padding: 50px; background: #f8f9fa; }
        .error-container { max-width: 500px; margin: 0 auto; background: white; padding: 40px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }
        .error-icon { font-size: 4rem; color: #ffc107; margin-bottom: 20px; }
        h1 { color: #ffc107; margin-bottom: 20px; }
        .btn { padding: 10px 20px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; display: inline-block; margin: 10px; }
        .btn:hover { background: #0056b3; }
    </style>
</head>
<body>
    <div class="error-container">
        <div class="error-icon">🔍</div>
        <h1>Page Not Found (404)</h1>
        <p>The page you are looking for could not be found.</p>
        <div>
            <a href="${pageContext.request.contextPath}/" class="btn">🏠 Go Home</a>
            <a href="${pageContext.request.contextPath}/login" class="btn">🔐 Login</a>
        </div>
    </div>
</body>
</html>