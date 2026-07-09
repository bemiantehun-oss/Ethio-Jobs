# EthioJobs Connect

Full-stack job application tracker for the Ethiopian job market.

## Stack

- Backend: Spring Boot, Spring Security, JWT, JavaMailSender, MySQL
- Frontend: React, Vite, React Router, Axios, Tailwind CSS, Recharts
- Storage: Local uploads for CV PDFs and company logos

## Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on `http://localhost:8081`.

Required environment values are listed in `backend/.env.example`.

Default admin bootstrap:

```text
ADMIN_EMAIL=admin@ethiojobsconnect.com
ADMIN_PASSWORD=ChangeMe123!
```

Change these values before using a real database.

## Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`.

## Implemented Modules

- Auth: register, login, refresh token, forgot password, verify email
- Users and roles: `ADMIN`, `COMPANY`, `RECRUITER`, `JOB_SEEKER`
- Profiles: company profile, candidate profile, CV upload, logo upload
- Jobs: list, search, detail, create, update, delete, status update
- Applications: apply, track mine, company status updates
- Interviews: schedule, list mine, update, delete
- Saved jobs
- Notifications with read-all
- Admin users, approvals, stats
- Analytics for Recharts dashboards
