<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hero-section">
    <div class="container">
        <div class="row align-items-center min-vh-50">
            <div class="col-lg-6">
                <h1 class="display-4 fw-bold text-primary">ABC Banking</h1>
                <p class="lead">Your trusted partner for secure online banking. Experience the future of banking with our comprehensive digital services.</p>
                
                <div class="d-flex gap-3 mt-4">
                    <a href="<c:url value='/auth/register'/>" class="btn btn-primary btn-lg">Get Started</a>
                    <a href="<c:url value='/auth/login'/>" class="btn btn-outline-primary btn-lg">Sign In</a>
                </div>
            </div>
            <div class="col-lg-6">
                <img src="<c:url value='/images/banking/hero-bg.jpg'/>" alt="Banking" class="img-fluid rounded">
            </div>
        </div>
    </div>
</div>

<div class="features-section py-5">
    <div class="container">
        <div class="row text-center">
            <div class="col-12 mb-5">
                <h2>Why Choose ABC Banking?</h2>
                <p class="lead text-muted">Experience banking like never before</p>
            </div>
        </div>
        
        <div class="row">
            <div class="col-md-4 mb-4">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <i class="fas fa-shield-alt fa-3x text-primary mb-3"></i>
                        <h5>Secure Banking</h5>
                        <p>Bank-grade security with advanced encryption to protect your data.</p>
                    </div>
                </div>
            </div>
            
            <div class="col-md-4 mb-4">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <i class="fas fa-mobile-alt fa-3x text-primary mb-3"></i>
                        <h5>24/7 Access</h5>
                        <p>Access your accounts anytime, anywhere with our online platform.</p>
                    </div>
                </div>
            </div>
            
            <div class="col-md-4 mb-4">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <i class="fas fa-headset fa-3x text-primary mb-3"></i>
                        <h5>Expert Support</h5>
                        <p>Get help when you need it with our dedicated customer support team.</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
