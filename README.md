# Payroll Management System

Spring Boot, PostgreSQL, and a static Nginx frontend for administrator login, employee management, attendance, and monthly payroll.

## Run with Docker Compose

1. Copy `.env.example` to `.env` and set unique values for `POSTGRES_PASSWORD`, `APP_JWT_SECRET` (at least 32 bytes), and `APP_ADMIN_PASSWORD` (at least 12 characters).
2. Run `docker compose up -d --build`.
3. Open `http://localhost/` (or the configured `HTTP_PORT`) and sign in with `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD`.

The backend is available through the frontend's `/api` proxy. `GET /api/health` is an unauthenticated health check. Compose waits for PostgreSQL and the backend health check before starting the frontend.

## API

- `POST /api/auth/login` with `{"username":"...","password":"..."}` returns a bearer token.
- `GET|POST /api/employees` lists active employees or creates one. `GET /api/employees?includeArchived=true` also includes archived employees.
- `DELETE /api/employees/{id}` archives an employee. Add `?hard=true` to permanently delete only when the employee has no payslips.
- `GET /api/attendance?from=YYYY-MM-DD&to=YYYY-MM-DD` lists attendance; `POST /api/attendance` records or updates a day's `PRESENT`, `ABSENT`, or `LEAVE` status.
- `POST /api/payroll/YYYY-MM/run` generates or recalculates monthly payslips. `GET /api/payroll/YYYY-MM` lists them.

All API routes except health and login require the administrator bearer token. Payroll prorates an employee's monthly compensation by recorded present/leave weekdays over weekdays in the month. Attendance and payroll history are persisted in PostgreSQL.

## Build and smoke check

Run `mvn -B -f backend/pom.xml verify`. The build includes a health-controller smoke test and GitHub Actions runs the same Maven verification on pushes and pull requests.

## Jenkins deployment to EC2

After the backend tests pass, Jenkins deploys builds from `main` to the EC2 private IP `172.31.4.40`. Before enabling the deploy stage:

1. On EC2, clone this repository into `~/payroll-management-system`, create `.env` from `.env.example`, replace the secret placeholders, and verify Docker Compose is installed and the SSH user can run Docker.
2. Add the EC2 deploy user's public key to `authorized_keys`. Allow SSH from the Jenkins agent to EC2 port 22.
3. Ensure the Jenkins Credentials Binding plugin is installed. Create an **SSH Username with private key** credential named `ec2-deploy-key` and a **Secret file** credential named `ec2-known-hosts`. The known-hosts file must include the verified SSH host-key entry for `172.31.4.40` (not only the public IP), obtained and checked through a trusted channel.

The deploy stage only runs for `main`. It connects to the private IP with strict host-key checking, verifies `.env` exists and has no example secret placeholders, fast-forward pulls `origin/main`, then runs `docker compose up -d --build`. Pull-request builds do not deploy. Allow SSH from the Jenkins agent to port 22 using an appropriately restricted security-group rule; do not expose SSH to all IPs.
