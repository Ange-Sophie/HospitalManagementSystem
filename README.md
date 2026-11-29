# Hospital and Medical Appointment Management System

A Spring Boot REST API starter for hospital users, patients, doctors, departments, appointments, medical records and prescriptions.

## Technology
- Java 21 bytecode (can be developed/run using a newer JDK such as JDK 27)
- Spring Boot 3.5.7, Maven
- Spring Security, JWT (JJWT), Google OAuth2 Client
- Spring Data JPA, MySQL
- Bean Validation, Springdoc OpenAPI

## 1. Requirements
- JDK 21 or newer (JDK 27 is acceptable)
- IntelliJ IDEA
- XAMPP with MySQL
- Internet connection for Maven dependency download

## 2. Database setup
1. Start **MySQL** in XAMPP.
2. Open `http://localhost/phpmyadmin`.
3. Create a database named `hospital_management_db`, or run `database/hospital_management_db.sql`.
4. Default local connection is `jdbc:mysql://localhost:3306/hospital_management_db`, username `root`, empty password.
5. If your MySQL password differs, set `DB_USERNAME` and `DB_PASSWORD` environment variables.

Hibernate creates/updates tables on first startup (`ddl-auto=update`).

## 3. Run in IntelliJ
1. Extract the ZIP.
2. IntelliJ: File > Open > select this project folder (the folder containing `pom.xml`).
3. Set Project SDK to your installed JDK (JDK 27 is fine).
4. Let IntelliJ import Maven dependencies.
5. Run `src/main/java/com/hospital/HospitalManagementSystemApplication.java`.

Or in PowerShell from the project folder:
```powershell
.\mvnw.cmd spring-boot:run
```
If the Maven Wrapper files are absent in your environment, use IntelliJ's Maven tool window and run `spring-boot:run`.

## 4. Configuration and secrets
The defaults in `application.properties` are for local development only. Before sharing/deploying:
- Set a long random `JWT_SECRET` (at least 32 bytes).
- Set `DB_USERNAME` and `DB_PASSWORD`.
- Configure `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` from Google Cloud Console.
- Never commit credentials or production secrets.

Add these properties to `application.properties` after obtaining Google OAuth credentials:
```properties
spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
spring.security.oauth2.client.registration.google.scope=openid,profile,email
spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/{registrationId}
```
Set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` as environment variables. Google OAuth2 callback URI for local development:
`http://localhost:8080/login/oauth2/code/google`

Google login is initiated at:
`http://localhost:8080/oauth2/authorization/google`

Google OAuth2 new users receive PATIENT role. Existing email accounts are not silently linked; implement a verified authenticated linking flow before production.

## 5. API quick test
Base URL: `http://localhost:8080`

### Register patient login account
`POST /api/auth/register`
```json
{
  "fullName": "Test Patient",
  "email": "patient@example.com",
  "password": "StrongPass123"
}
```
Response contains a JWT token. Copy it.

### Login
`POST /api/auth/login`
```json
{
  "email": "patient@example.com",
  "password": "StrongPass123"
}
```

For protected endpoints, add header:
`Authorization: Bearer YOUR_TOKEN`

### Main endpoints
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public; creates PATIENT |
| POST | `/api/auth/login` | Public |
| GET | `/api/departments` | Public |
| POST | `/api/departments` | ADMIN |
| POST | `/api/patients` | ADMIN, RECEPTIONIST |
| GET | `/api/patients` | ADMIN, DOCTOR, NURSE, RECEPTIONIST |
| GET | `/api/patients/{id}` | Staff or owning patient |
| POST | `/api/doctors` | ADMIN |
| GET | `/api/doctors` | Authenticated users |
| POST | `/api/appointments` | PATIENT (own), RECEPTIONIST, ADMIN |
| GET | `/api/appointments/mine` | PATIENT, DOCTOR |
| GET | `/api/appointments` | ADMIN, RECEPTIONIST |
| PATCH | `/api/appointments/{id}/status?status=APPROVED` | ADMIN, DOCTOR, RECEPTIONIST |
| POST | `/api/medical-records` | DOCTOR |
| GET | `/api/medical-records/mine` | PATIENT |
| GET | `/api/medical-records/patient/{patientId}` | ADMIN, DOCTOR, NURSE, owning PATIENT |
| POST | `/api/prescriptions` | DOCTOR |

### Swagger
`http://localhost:8080/swagger-ui.html`

### Important first-run note
There is intentionally no public ADMIN registration endpoint. For a local demo only:
1. Register a normal account using `/api/auth/register`.
2. In phpMyAdmin, select `hospital_management_db` and run the following SQL, replacing the email:
```sql
DELETE ur FROM user_roles ur
JOIN users u ON u.id = ur.user_id
WHERE u.email = 'admin@example.com';
INSERT INTO user_roles (user_id, role)
SELECT id, 'ADMIN' FROM users WHERE email = 'admin@example.com';
```
Never allow users to choose their own role at public registration. Staff-account provisioning and complete user/role administration are follow-up implementation tasks.

## 6. GitHub
From PowerShell in the folder containing `pom.xml`:
```powershell
git init
git add .
git commit -m "Initial hospital management REST API"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/HospitalManagementSystem.git
git push -u origin main
```
Create an empty GitHub repository first. Replace `YOUR-USERNAME` with your GitHub username. Do not commit Google credentials, real patient data, or production secrets.

## 7. Current implementation scope / work still required
This is an academic starter implementation, not a certified clinical system. Before claiming production readiness, complete and test:
- Admin/staff provisioning and role assignment workflows.
- Full doctor-assignment checks for medical-record creation and appointment status changes.
- Appointment overlap protection at database/transaction level, including time ranges and concurrent requests.
- Nurse observation workflow and doctor availability management.
- Prescription and medical-record resource-level authorization.
- Pagination/sorting, audit history, integration tests and robust API error mapping.
- OAuth2 success handling/token delivery and secure account-linking workflow.
- HTTPS, secret management, rate limiting, privacy controls, backup and deployment hardening.

Do not use real patient data in development or demonstrations.
