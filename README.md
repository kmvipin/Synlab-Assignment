# Recruitment Management System

## Setup Instructions

1. **Prerequisites**
    - Java 17 or higher
    - Maven 3.6+

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Application will start on port 8080**
    - API Base URL: http://localhost:8080
    - H2 Console: http://localhost:8080/h2-console

## API Endpoints

### Authentication APIs
- **POST /signup** - Register a new user
- **POST /login** - Login and get JWT token

### Applicant APIs
- **POST /uploadResume** - Upload resume (PDF/DOCX only)
- **GET /jobs** - View all job openings
- **GET /jobs/apply?job_id={id}** - Apply to a job

### Admin APIs
- **POST /admin/job** - Create a job opening
- **GET /admin/job/{job_id}** - Get job details with applicants
- **GET /admin/applicants** - Get all applicants
- **GET /admin/applicant/{applicant_id}** - Get applicant profile details

## Testing the APIs

### 1. Create Admin User
```bash
curl -X POST http://localhost:8080/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin User",
    "email": "admin@example.com",
    "password": "admin123",
    "userType": "ADMIN",
    "profileHeadline": "System Administrator",
    "address": "123 Admin Street"
  }'
```

### 2. Create Applicant User
```bash
curl -X POST http://localhost:8080/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "john123",
    "userType": "APPLICANT",
    "profileHeadline": "Software Developer",
    "address": "456 Developer Ave"
  }'
```

### 3. Login as Admin
```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
  }'
```

### 4. Create Job (use token from login)
```bash
curl -X POST http://localhost:8080/admin/job \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" \
  -d '{
    "title": "Senior Java Developer",
    "description": "Looking for experienced Java developer",
    "companyName": "Tech Corp"
  }'
```

### 5. Upload Resume (as applicant)
```bash
curl -X POST http://localhost:8080/uploadResume \
  -H "Authorization: Bearer YOUR_APPLICANT_TOKEN" \
  -F "file=@/path/to/resume.pdf"
```

### 6. View Jobs
```bash
curl -X GET http://localhost:8080/jobs \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 7. Apply to Job
```bash
curl -X GET "http://localhost:8080/jobs/apply?job_id=1" \
  -H "Authorization: Bearer YOUR_APPLICANT_TOKEN"
```

### 8. View All Applicants (Admin only)
```bash
curl -X GET http://localhost:8080/admin/applicants \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

### 9. View Applicant Details (Admin only)
```bash
curl -X GET http://localhost:8080/admin/applicant/1 \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

## Project Structure
```
src/main/java/com/recruitment/
├── RecruitmentManagementApplication.java
├── controller/
│   ├── AuthController.java
│   ├── ResumeController.java
│   ├── JobController.java
│   └── AdminController.java
├── service/
│   ├── AuthService.java
│   ├── ResumeService.java
│   ├── JobService.java
│   └── AdminService.java
├── entity/
│   ├── User.java
│   ├── Profile.java
│   └── Job.java
├── repository/
│   ├── UserRepository.java
│   ├── ProfileRepository.java
│   └── JobRepository.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
├── dto/
│   └── [Various DTO classes]
└── exception/
    └── GlobalExceptionHandler.java
```

## Features Implemented
✅ User registration and authentication
✅ JWT token-based authorization
✅ Role-based access control (Admin/Applicant)
✅ Resume upload (PDF/DOCX only)
✅ Resume parsing using third-party API
✅ Job creation by admins
✅ Job application by applicants
✅ View all applicants (Admin)
✅ View applicant profiles with extracted resume data
✅ H2 in-memory database
✅ Global exception handling

## Database
- Using H2 in-memory database
- Access H2 Console: http://localhost:8080/h2-console
    - JDBC URL: jdbc:h2:mem:recruitmentdb
    - Username: sa
    - Password: (leave empty)

## Notes
- Resume files are stored in ./uploads directory
- The third-party resume parser API is integrated
- All authenticated endpoints require Bearer token in Authorization header
- File size limit: 10MB