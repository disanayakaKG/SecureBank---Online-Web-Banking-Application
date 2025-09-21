// ===== BANKING COMMON JAVASCRIPT =====

// === MOBILE MENU TOGGLE ===
function toggleMobileMenu() {
    const sidebar = document.getElementById('sidebar');
    const toggle = document.querySelector('.mobile-menu-toggle');
    
    sidebar.classList.toggle('active');
    toggle.classList.toggle('active');
}

// === PAGE LOADING ANIMATION ===
document.addEventListener('DOMContentLoaded', function() {
    // Add fade-in animation to cards
    const cards = document.querySelectorAll('.card');
    cards.forEach((card, index) => {
        card.classList.add('card-fade-in');
        card.style.animationDelay = (index * 0.1) + 's';
    });
    
    // Add active class to current page navigation
    setActiveNavigation();
    
    // Initialize form animations
    initializeFormAnimations();
    
    // Initialize notification system
    initializeNotifications();
});

// === NAVIGATION ACTIVE STATE ===
function setActiveNavigation() {
    const currentPath = window.location.pathname;
    const navItems = document.querySelectorAll('.sidebar-nav-item');
    
    navItems.forEach(item => {
        if (item.getAttribute('href') === currentPath) {
            item.classList.add('active');
        }
    });
}

// === FORM ANIMATIONS ===
function initializeFormAnimations() {
    // Float labels for inputs
    const inputs = document.querySelectorAll('.form-floating input');
    inputs.forEach(input => {
        input.addEventListener('focus', function() {
            this.parentElement.classList.add('focused');
        });
        
        input.addEventListener('blur', function() {
            if (!this.value) {
                this.parentElement.classList.remove('focused');
            }
        });
    });
}

// === NOTIFICATION SYSTEM ===
let notificationQueue = [];

function showNotification(message, type = 'info', duration = 4000) {
    const notification = createNotificationElement(message, type);
    document.body.appendChild(notification);
    
    // Show notification
    setTimeout(() => {
        notification.classList.add('show');
    }, 100);
    
    // Hide notification
    setTimeout(() => {
        notification.classList.add('hide');
        setTimeout(() => {
            document.body.removeChild(notification);
        }, 400);
    }, duration);
}

function createNotificationElement(message, type) {
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    
    const icon = getNotificationIcon(type);
    
    notification.innerHTML = `
        <div style="display: flex; align-items: center;">
            <i class="bi ${icon}" style="margin-right: 0.75rem; font-size: 1.25rem;"></i>
            <div>
                <strong>${getNotificationTitle(type)}</strong>
                <p style="margin: 0; margin-top: 0.25rem;">${message}</p>
            </div>
        </div>
    `;
    
    return notification;
}

function getNotificationIcon(type) {
    const icons = {
        success: 'bi-check-circle-fill',
        error: 'bi-exclamation-triangle-fill',
        warning: 'bi-exclamation-circle-fill',
        info: 'bi-info-circle-fill'
    };
    return icons[type] || icons.info;
}

function getNotificationTitle(type) {
    const titles = {
        success: 'Success',
        error: 'Error',
        warning: 'Warning',
        info: 'Information'
    };
    return titles[type] || titles.info;
}

function initializeNotifications() {
    // Check for flash messages from server
    const flashMessages = document.querySelectorAll('[data-flash-message]');
    flashMessages.forEach(element => {
        const message = element.getAttribute('data-flash-message');
        const type = element.getAttribute('data-flash-type') || 'info';
        showNotification(message, type);
        element.remove();
    });
}

// === LOADING STATES ===
function showLoading(button) {
    if (button) {
        button.disabled = true;
        button.innerHTML = '<span class="loading-spinner"></span> Loading...';
    }
}

function hideLoading(button, originalText) {
    if (button) {
        button.disabled = false;
        button.innerHTML = originalText;
    }
}

// === FORM SUBMISSION WITH LOADING ===
function submitFormWithLoading(form, submitButton) {
    const originalText = submitButton.innerHTML;
    showLoading(submitButton);
    
    // Simulate API call delay (remove in production)
    setTimeout(() => {
        form.submit();
    }, 500);
}

// === CONFIRM DIALOGS ===
function confirmAction(message, callback) {
    if (confirm(message)) {
        callback();
    }
}

// === FORMAT CURRENCY ===
function formatCurrency(amount) {
    return new Intl.NumberFormat('en-LK', {
        style: 'currency',
        currency: 'LKR'
    }).format(amount);
}

// === FORMAT DATE ===
function formatDate(dateString) {
    return new Date(dateString).toLocaleDateString('en-LK');
}

// === COPY TO CLIPBOARD ===
function copyToClipboard(text) {
    navigator.clipboard.writeText(text).then(() => {
        showNotification('Copied to clipboard', 'success', 2000);
    }).catch(() => {
        showNotification('Failed to copy', 'error', 2000);
    });
}

// === SMOOTH SCROLL ===
function smoothScrollTo(elementId) {
    const element = document.getElementById(elementId);
    if (element) {
        element.scrollIntoView({ behavior: 'smooth' });
    }
}

// === AUTO-HIDE ALERTS ===
document.addEventListener('DOMContentLoaded', function() {
    const alerts = document.querySelectorAll('.alert[data-auto-hide]');
    alerts.forEach(alert => {
        const delay = parseInt(alert.getAttribute('data-auto-hide')) || 5000;
        setTimeout(() => {
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-20px)';
            setTimeout(() => {
                alert.remove();
            }, 300);
        }, delay);
    });
});

// === RESPONSIVE TABLE ===
function makeTablesResponsive() {
    const tables = document.querySelectorAll('table');
    tables.forEach(table => {
        if (!table.parentElement.classList.contains('table-responsive')) {
            const wrapper = document.createElement('div');
            wrapper.className = 'table-responsive';
            table.parentNode.insertBefore(wrapper, table);
            wrapper.appendChild(table);
        }
    });
}

// === INITIALIZE ON PAGE LOAD ===
document.addEventListener('DOMContentLoaded', function() {
    makeTablesResponsive();
});