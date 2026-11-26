# LoanFlow – Loan Application Workflow Management System

A full-stack banking workflow portfolio project built with Java 17, Spring Boot, Spring Security, JWT, React, and MySQL.

## Features
- Customer registration and JWT login
- Four roles: ADMIN, CUSTOMER, LOAN_OFFICER, APPROVER
- Loan application submission and customer-scoped application listing
- Controlled status transitions
- Document upload and verification metadata
- Separate approval decisions and approver-only final decisions
- Audit trail for registration, application, document, status, and approval actions
- Responsive emerald/ivory/teal dashboard UI

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 20+
- MySQL 8+

## 1. Database setup
Start MySQL. Open `src/main/resources/application.properties` and change:
`spring.datasource.username` and `spring.datasource.password` to your local MySQL credentials.
The database `loanflow_db` is created automatically by the JDBC URL.

## 2. Start backend
From the project root:
```powershell
mvn spring-boot:run
```
Backend: `http://localhost:8082`

## 3. Start frontend
Open another PowerShell terminal:
```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```
Open the Vite URL, normally `http://localhost:5173`.

## API overview
- `POST /api/auth/register` – customer registration
- `POST /api/auth/login` – returns JWT token
- `POST /api/loans` – customer submits loan request
- `GET /api/loans` – customers see their own applications; staff roles see all
- `PATCH /api/loans/{id}/status` – ADMIN/LOAN_OFFICER controlled workflow update
- `POST /api/loans/{id}/documents` – upload a document (`documentType`, `file`)
- `PATCH /api/loans/{id}/documents/{documentId}/verify` – ADMIN/LOAN_OFFICER verification
- `POST /api/loans/{id}/approvals` – ADMIN/APPROVER final decision
- `GET /api/audit-logs` – staff roles only

Send `Authorization: Bearer <token>` for protected endpoints.

## Important implementation notes
- The UI currently uses local demo data so the dashboard can be explored immediately. The REST API and backend security are separate and can be connected to the UI as the next integration step.
- For local demo convenience, register a customer through the API. To create staff users, insert users with BCrypt-encoded passwords and the appropriate role into the `users` table, or add an admin-only staff provisioning endpoint before deployment.
- File uploads are stored in the local `uploads/` directory. For production, use private object storage, strict file-type validation, malware scanning, access-controlled downloads, and retention rules.
- Change the JWT secret and database credentials before any deployment. This is a learning/portfolio project, not a production lending decision system.
- No real credit scoring, KYC verification, or actual loan disbursement is performed.
