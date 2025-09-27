# 🏦 Sri Lanka Online Banking System - API Controllers Documentation

## 📋 **Overview**
This document provides a comprehensive overview of all API controllers in the Sri Lanka Online Banking System. All API controllers are organized in the `controller/api` package for better maintainability and clear separation of concerns.

## 🏗️ **API Controller Architecture**

### 📁 **Package Structure**
```
com.bank.online_web_bank.controller.api/
├── AdminApiController.java          # IT Personnel/System Administration
├── AuthApiController.java           # Authentication & Session Management
├── BankManagerApiController.java    # Executive Management Operations
├── CashierApiController.java        # Teller Operations & Customer Service
├── CustomerApiController.java       # Customer Banking Operations
├── LoanApiController.java           # Loan Management & Processing
├── StaffApiController.java          # Staff CRUD Operations (IT Admin)
└── SupportApiController.java        # Customer Support & Ticketing
```

## 🎯 **API Controllers Details**

### 1. **AuthApiController** (`/api/auth/*`)
**Purpose:** Comprehensive authentication and session management
**Security:** Public endpoints (login/register) + Authenticated endpoints
**Key Features:**
- Customer registration (`POST /api/auth/register/customer`)
- User login with session management (`POST /api/auth/login`)
- Legacy customer login support (`POST /api/auth/customer/login`)
- Staff login with role-based routing (`POST /api/auth/staff/login`)
- Password management (forgot/change password)
- Session status checking (`GET /api/auth/session/status`)
- Secure logout with session invalidation (`POST /api/auth/logout`)
- Demo account authentication for testing

### 2. **AdminApiController** (`/api/admin/*`)
**Purpose:** IT Personnel system administration
**Security:** `@PreAuthorize("hasRole('IT_PERSONNEL')")` 
**Key Features:**
- Admin dashboard with system metrics (`GET /api/admin/dashboard`)
- Complete user management (CRUD operations)
- Staff user creation (`POST /api/admin/users/staff`)
- User status management (`PUT /api/admin/users/{userId}/status`)
- Password reset functionality (`POST /api/admin/users/{userId}/reset-password`)
- System configuration management (`GET/PUT/POST /api/admin/system/config`)
- Audit log monitoring (`GET /api/admin/system/audit-logs`)
- System health checks (`GET /api/admin/health`)

### 3. **CustomerApiController** (`/api/customer/*`)
**Purpose:** Customer banking operations and profile management
**Security:** Customer authentication required
**Key Features:**
- Profile management (`GET/PUT /api/customer/profile`)
- Account management (`GET /api/customer/accounts`)
- Account balance inquiries (`GET /api/customer/accounts/{id}/balance`)
- Transaction history (`GET /api/customer/transactions`)
- Money transfers (`POST /api/customer/transactions/transfer`)
- Transaction receipts (`GET /api/customer/transactions/{id}/receipt`)
- Beneficiary management (CRUD operations)
- Loan applications (`POST /api/customer/loans/apply`)
- KYC document management
- Support ticket creation

### 4. **CashierApiController** (`/api/cashier/*`)
**Purpose:** Teller operations and customer service
**Security:** `@PreAuthorize("hasRole('CASHIER') or hasRole('BANK_MANAGER')")`
**Key Features:**
- Customer search (`GET /api/cashier/customers/search`)
- Customer management (`GET/PUT /api/cashier/customers`)
- New customer registration (`POST /api/cashier/customers/register`)
- Account creation (`POST /api/cashier/accounts`)
- Cashier dashboard with statistics (`GET /api/cashier/dashboard`)
- Cash position tracking (`GET /api/cashier/cash-position`)
- Daily transaction reports (`GET /api/cashier/reports/daily`)

### 5. **LoanApiController** (`/api/loan/*`)
**Purpose:** Loan management and processing (formerly LoanOfficerController)
**Security:** `@PreAuthorize("hasRole('LOAN_MANAGER') or hasRole('BANK_MANAGER')")`
**Key Features:**
- Loan officer dashboard (`GET /api/loan/dashboard`)
- Pending loan applications (`GET /api/loan/applications/pending`)
- Loan application details (`GET /api/loan/applications/{id}`)
- Loan approval/rejection (`POST /api/loan/applications/{id}/approve|reject`)
- Loan status updates (`PUT /api/loan/applications/{id}/status`)
- KYC status checking (`GET /api/loan/applications/{id}/kyc-status`)
- Overdue loan management (`GET /api/loan/overdue`)
- Loan product management (CRUD operations)
- Loan disbursement operations

### 6. **BankManagerApiController** (`/api/manager/*`)
**Purpose:** Executive management and oversight (formerly ManagerController)
**Security:** `@PreAuthorize("hasRole('BANK_MANAGER')")`
**Key Features:**
- Executive dashboard (`GET /api/manager/dashboard`)
- Staff management (`GET/POST /api/manager/staff`)
- Staff performance metrics (`GET /api/manager/staff/{id}/performance`)
- Financial reports (`GET /api/manager/reports/financial`)
- High-value transaction monitoring (`GET /api/manager/risk/high-value-transactions`)
- High-value loan approvals (`POST /api/manager/loans/{id}/approve`)
- Loan portfolio overview (`GET /api/manager/loans/portfolio`)

### 7. **SupportApiController** (`/api/support/*`)
**Purpose:** Customer support and ticket management (formerly CustomerSupportController)
**Security:** `@PreAuthorize("hasRole('CUSTOMER_SUPPORT') or hasRole('BANK_MANAGER')")`
**Key Features:**
- Support dashboard (`GET /api/support/dashboard`)
- Ticket management with filters (`GET /api/support/tickets`)
- Ticket details (`GET /api/support/tickets/{id}`)
- Ticket assignment (`POST /api/support/tickets/{id}/assign`)
- Status updates (`PUT /api/support/tickets/{id}/status`)
- Ticket resolution (`POST /api/support/tickets/{id}/resolve`)
- Ticket escalation (`POST /api/support/tickets/{id}/escalate`)
- Staff-initiated ticket creation (`POST /api/support/tickets/create-for-customer`)
- Performance reports (`GET /api/support/reports/performance`)

### 8. **StaffApiController** (`/api/staff/*`)
**Purpose:** Staff CRUD operations for IT administrators
**Security:** IT Personnel access (used by IT dashboard)
**Key Features:**
- Complete staff listing (`GET /api/staff`)
- Individual staff details (`GET /api/staff/{id}`)
- Staff creation (`POST /api/staff`)
- Staff updates (`PUT /api/staff/{id}`)
- Staff deletion (`DELETE /api/staff/{id}`)
- Available roles listing (`GET /api/staff/roles`)
- Demo staff data management

## 🔒 **Security Features**

### **Role-Based Access Control**
- **IT_PERSONNEL:** Full system access (Admin APIs)
- **BANK_MANAGER:** Executive oversight (Manager + other role APIs)
- **LOAN_MANAGER:** Loan operations (Loan APIs)
- **CASHIER:** Teller operations (Cashier APIs)
- **CUSTOMER_SUPPORT:** Support operations (Support APIs)
- **CUSTOMER:** Personal banking (Customer APIs)

### **Authentication Methods**
- Session-based authentication with HttpSession
- IP address tracking for security
- User agent logging
- Automatic session timeout (1 hour)
- Secure logout with session invalidation

### **API Response Format**
All APIs use standardized `ApiResponse<T>` format:
```json
{
  "success": boolean,
  "message": "string",
  "data": T,
  "errorDetails": "string (optional)",
  "path": "string"
}
```

## 🚀 **Demo Accounts**

### **Staff Accounts**
- **IT Admin:** `admin@bank.lk` / `admin123` (IT_PERSONNEL)
- **Bank Manager:** `manager@bank.lk` / `manager123` (BANK_MANAGER)
- **Loan Manager:** `loan@bank.lk` / `loan123` (LOAN_MANAGER)
- **Cashier:** `cashier@bank.lk` / `cashier123` (CASHIER)
- **Support:** `support@bank.lk` / `support123` (CUSTOMER_SUPPORT)

### **Customer Account**
- **Customer:** `customer@bank.lk` / `customer123` (CUSTOMER)

## 🔧 **Integration Notes**

### **Frontend Integration**
- All APIs are CORS-enabled for frontend integration
- Dashboard URLs are role-based and automatically routed
- Session management is handled transparently
- Error handling follows consistent patterns

### **Service Layer Integration**
- Controllers use `@Autowired` services for business logic
- Comprehensive error handling with try-catch blocks
- Audit logging integration for security tracking
- Transaction management for data consistency

## 📝 **Development Notes**

### **Completed Reorganization**
- All API controllers moved to `/api` package
- Clean separation between API and Web controllers
- Consistent naming convention (EntityApiController)
- Removed duplicate controllers from main package
- Updated all package declarations and imports

### **Next Steps**
- Controllers are ready for Spring Boot application
- Frontend dashboards can integrate with these APIs
- Database services are already integrated
- Security configuration supports role-based access

---

**🏦 Sri Lanka Online Banking System - Complete API Architecture Ready for Production**