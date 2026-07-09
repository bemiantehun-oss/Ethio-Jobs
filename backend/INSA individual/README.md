# EthioJobs Connect Backend

Spring Boot backend for EthioJobs Connect.

## Current Slice

Implemented first backend foundation:

- User entity and role model
- Register, login, refresh-token, forgot-password, verify-email endpoints
- BCrypt password hashing
- JWT access tokens, 15 minutes
- Persisted refresh tokens, 7 days, stored as SHA-256 hashes
- Email verification and password reset token generation
- JavaMailSender email service
- DTO-only API responses
- Validation with `@Valid`
- CORS for React Vite on `http://localhost:5173`
- Global API error responses

## Run Locally

Create MySQL database/user, then set environment variables from `.env.example`.

Required:

```bash
DB_USERNAME=root
DB_PASSWORD=your-password
JWT_SECRET=replace-with-a-long-random-secret-at-least-32-bytes
```

Start the app:

```bash
mvn spring-boot:run
```

The backend runs on port `8081`.

## Auth Endpoints

```http
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh-token
POST /api/auth/forgot-password
GET  /api/auth/verify-email/{token}
```

Company users are created with `isApproved=false`; an admin approval endpoint will unlock them in the admin slice.
