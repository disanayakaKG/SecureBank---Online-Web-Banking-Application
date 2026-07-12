# 🏦 SecureBank - Online Web Banking Application

SecureBank is a state-of-the-art Online Web Banking Application built using **Spring Boot**, **Hibernate**, and **MySQL**. It features distinct portals for banking customers and banking staff (such as cashiers and IT administrators) with clean dashboard designs, animations, and security controls.

---

## 🌟 Key Features

### 1. Customer Portal
*   **User Onboarding & OTP**: Register and verify accounts securely with multi-factor authentication (email/OTP).
*   **Account Management**:
    *   View active account balances and account number information.
    *   **Request New Accounts**: Submit online requests to open Savings, Current, or Fixed Deposit accounts with a custom initial deposit.
    *   Track account request status (Pending/Approved/Rejected) and read comments from bank admins.
*   **Transaction Desk**:
    *   Perform instant transfers between own accounts.
    *   Perform internal transfers to other customers within the bank.
    *   Execute external payments to other banks.
    *   Save and manage frequent payees in the Beneficiary Book.
*   **Loan Center**:
    *   View active loan details, monthly payment calculations, and schedules.
    *   Apply online for loan products (Home Loans, Personal Loans, Car Loans) with customized disbursement accounts.
*   **Interactive Support**: Submit support tickets and view messaging history with customer support.
*   **KYC Portal**: Upload and submit identification documents (NIC/Passport) for security verification.

### 2. Staff & Admin Portal
*   **Cashier Operations Desk**:
    *   Counter service for direct cash deposits and withdrawals.
    *   Inter-account bank transfers.
    *   Search and manage customer records.
*   **IT Administrator Controls**:
    *   **Account Requests Review**: View, approve, or reject customer account opening requests with admin notes. (Approvals automatically instantiate active customer accounts).
    *   **Transaction Limit Control**: Adjust customer daily transaction limits and approve change requests.
    *   **User Registry**: Suspend/unsuspend, modify user details, and onboard new staff.
    *   **System Audit Logging**: Search and track all administrative events for compliance and security auditing.
    *   **System Health Monitor**: Track CPU, memory, and database connection pools.

---

## 🛠️ Technology Stack
*   **Backend**: Java 17, Spring Boot, Spring Security, JPA/Hibernate
*   **Database**: MySQL
*   **Frontend Template**: Thymeleaf (HTML5 / ES6 Javascript)
*   **Styling**: Vanilla CSS with custom design variables

---

## ⚙️ Setup & Installation

### 1. Database Setup
1. Open your MySQL client and create the database:
   ```sql
   CREATE DATABASE online_banking_db;
   ```
2. Configure the database credentials in `src/main/resources/application.properties` (or `application.yml`):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/online_banking_db?useSSL=false&serverTimezone=UTC
   spring.datasource.username=YOUR_MYSQL_USERNAME
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   spring.jpa.hibernate.ddl-auto=update
   ```

### 2. Build and Run
Build the executable package and start the application using the Maven wrapper:
```bash
# Build
./mvnw clean install

# Run
./mvnw spring-boot:run
```
The application will launch on port **`8080`**.

---

## 🔑 Default Credentials

To explore the application immediately, use these default accounts (password is **`TestPassword123!`** for both):

| Portal | Login URL | Email | Password |
| :--- | :--- | :--- | :--- |
| **Customer Portal** | `http://localhost:8080/login` | `gs449031@gmail.com` | `TestPassword123!` |
| **IT Admin Portal** | `http://localhost:8080/staff/login` | `admin@bank.lk` | `TestPassword123!` |

---
