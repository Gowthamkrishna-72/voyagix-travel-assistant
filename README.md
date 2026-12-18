# Voyagix — Smart Travel & Booking Intelligence

## 1. Project Overview
Voyagix is a full-stack Database Management System (DBMS) and travel booking web application built with **Spring Boot 3.2**, **Spring JDBC**, **MySQL 8.0**, **Spring Security**, and a responsive vanilla JavaScript single-page application (SPA). It supports destination discovery, hotel/flight/activity reservations, combo bookings, payment & refund tracking, role-based access control (RBAC + MAC clearance), XML itinerary import/export, and an AI travel assistant powered by Google Gemini with a built-in heuristic NLP fallback.

## 2. Problem Statement
Travelers often rely on disconnected platforms for hotels, flights, and local activities, while travel agencies and administrators need unified relational tracking, role-based inventory management, and clear spend analytics without sacrificing data security.

## 3. Project Objectives
- Provide a normalized relational MySQL schema (`users`, `destinations`, `hotels`, `flights`, `activities`, `bookings`, `flight_bookings`, `activity_bookings`, `payments`) with foreign keys, check constraints, and indexes.
- Enforce parameterized SQL queries via `JdbcTemplate` and role/clearance-based access control.
- Protect sensitive user PII (phone, address) at rest with AES-256-GCM and passwords with BCrypt.
- Deliver an intuitive, responsive SPA with dark/light theme support and an AI travel copilot.

## 4. Main Features
- **Authentication & Profile Management**: Session-based registration, login, logout, and encrypted profile editing (`/api/auth/**`).
- **Travel Search & Discovery**: Filter destinations, hotels (by destination, price, star rating, pool, Wi-Fi, breakfast), flights, and activities.
- **Combo & Standalone Bookings**: Book hotels with automatic room calculation (`ceil(guests / roomCapacity)`), optional flights, and date-validated activities in a single `@Transactional` flow, or book flights/activities standalone.
- **Payments & Automatic Refunds**: Records `PAID` transactions on booking and `REFUNDED` entries on cancellation.
- **AI Travel Copilot**: Natural-language query parsing via Google Gemini API with automatic offline heuristic NLP fallback (`AiClient`).
- **XML Itinerary Import/Export**: Export bookings to structured XML (`/api/xml/export`) and import itineraries (`/api/xml/import`) with XXE protection.

## 5. Additional Features
- **Native SQL Analytics Dashboard** (`/api/analytics/**`): Join queries, scalar subqueries, correlated subqueries, `EXISTS` queries, `GROUP BY`/`HAVING`, and admin-only user spend reports.
- **Travel Agent Workspace**: Add/delete hotels and activities (`TRAVEL_AGENT` and `ADMIN` roles).
- **Admin Control Center**: Manage flights, view platform metrics, and audit user spend (`ADMIN` role).

## 6. Technology Stack
- **Backend**: Java 17+, Spring Boot 3.2.5 (`spring-boot-starter-web`, `spring-boot-starter-jdbc`, `spring-boot-starter-security`, `spring-boot-starter-validation`), Jackson XML (`jackson-dataformat-xml`).
- **Database**: MySQL 8.0 (`mysql-connector-j`).
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (SPA hash router, dark/light theme).
- **Testing**: JUnit 5, Spring Boot Test, Spring Security Test, MockMvc.
- **Containerization & CI**: Docker, Docker Compose, GitHub Actions.

## 7. System Requirements
- **Java**: JDK 17 or newer
- **Maven**: 3.9+
- **MySQL**: 8.0+
- **Optional**: Docker & Docker Compose v2

## 8. Architecture Overview
```text
Browser SPA (static/index.html + js/*)
        │  HTTPS / HTTP + JSESSIONID + X-XSRF-TOKEN
        ▼
Spring Security Filter Chain (CSRF, CORS, Security Headers, RBAC)
        │
        ▼
REST Controllers (/api/auth, /api/public, /api/bookings, /api/ai, /api/xml, /api/agent, /api/admin, /api/analytics)
        │
        ├──► Services (@Transactional business logic, EncryptionUtil AES-256-GCM, AiClient)
        │
        ▼
DAOs (Spring JdbcTemplate parameterized SQL) ──► MySQL 8.0 (travel_assistant)
```

## 9. Project Folder Structure
```text
travel-assistant-v7/
├── .github/workflows/ci.yml      # GitHub Actions CI pipeline
├── .github/dependabot.yml        # Automated dependency updates
├── src/main/java/com/travelassistant/
│   ├── ai/                       # AiClient (Gemini + NLP fallback), Intent, QueryValidator
│   ├── config/                   # SecurityConfig, XmlSecurityConfig, DataSeeder
│   ├── controller/               # REST controllers
│   ├── dao/                      # JdbcTemplate DAOs & RowMappers
│   ├── dto/                      # Request/Response DTOs with Bean Validation
│   ├── exception/                # GlobalExceptionHandler & custom exceptions
│   ├── model/                    # Domain models
│   ├── security/                 # EncryptionUtil (AES-256-GCM), LoginRateLimiter, SecurityService
│   └── service/                  # Transactional services
├── src/main/resources/
│   ├── application.properties    # Environment-driven configuration
│   ├── schema.sql                # Idempotent MySQL DDL with indexes & constraints
│   └── static/                   # Frontend SPA (index.html, css/, js/)
├── src/test/                     # Unit & integration tests + application-test.properties
├── .env.example                  # Environment variable template
├── Dockerfile                    # Multi-stage production container image
├── docker-compose.yml            # MySQL + App stack
├── pom.xml                       # Maven manifest
└── start.sh                      # Linux/macOS startup script
```

## 10. Screenshots
_Screenshots are not included in this repository. Once running locally at `http://localhost:8080`, you can capture screenshots of the Home, Hotels, Bookings, Insights, AI Assistant, Agent Workspace, and Admin Panel views._

## 11. Prerequisites
Ensure `java -version` (17+), `mvn -version` (3.9+), and `mysql --version` (8.0+) are installed and available on your `PATH`.

## 12. Download and Setup Instructions
```bash
git clone <your-repository-url>
cd travel-assistant-v7
cp .env.example .env
```

## 13. Installation Instructions
```bash
mvn -B dependency:resolve
```

## 14. Environment Variable Configuration
Edit `.env` (never commit `.env` to Git):
| Variable | Required | Description |
| :--- | :--- | :--- |
| `DB_URL` | Yes | JDBC URL (e.g. `jdbc:mysql://localhost:3306/travel_assistant?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`) |
| `DB_USERNAME` | Yes | MySQL username |
| `DB_PASSWORD` | Yes | MySQL password |
| `APP_CRYPTO_KEY` | Yes | Encryption key for PII (minimum 16 characters; 32+ recommended) |
| `GEMINI_API_KEY` | No | Google Gemini API key (if omitted, heuristic NLP fallback is used) |
| `CORS_ALLOWED_ORIGINS` | No | Comma-separated allowed origins (default `http://localhost:8080`) |
| `COOKIE_SECURE` | No | Set `true` behind HTTPS in production (default `false`) |
| `APP_SEED_DEMO_USERS` | No | Set `true` in dev to seed `alice`, `agent`, `admin` on an empty DB (default `false`) |

## 15. API Key Configuration
To enable Gemini-powered natural language intent parsing, obtain an API key from Google AI Studio and set `GEMINI_API_KEY` in `.env` or your hosting provider's secret store. Leave it empty to use the built-in heuristic NLP parser.

## 16. Database Configuration & Initialisation
Create the database in MySQL 8.0:
```sql
CREATE DATABASE IF NOT EXISTS travel_assistant CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS travel_assistant_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
`schema.sql` runs automatically on startup (`spring.sql.init.mode=always`). If you have a catalog seed SQL file (such as `dbms_project_data.sql`), import it once into `travel_assistant`:
```bash
mysql -u root -p travel_assistant < dbms_project_data.sql
```

## 17. How to Run the Application
### Option A: Using Maven / Startup Script
On Linux/macOS:
```bash
chmod +x start.sh
./start.sh
```
On Windows (PowerShell):
```powershell
# Load .env variables into current session or set them, then:
mvn spring-boot:run
```
Or double-click `start_project.bat` in the parent folder (after creating `.env` inside `travel-assistant-v7`).

### Option B: Using Docker Compose
```bash
docker compose up --build
```
Then open `http://localhost:8080`.

## 18. How to Use the Application
1. Browse destinations, hotels, flights, and activities from the navigation bar.
2. Sign in or create an account (`Get started`). If `APP_SEED_DEMO_USERS=true` in development, demo accounts `alice / alice123` (Customer), `agent / agent123` (Travel Agent), and `admin / admin123` (Admin) are created on an empty `users` table.
3. Book a hotel stay with optional flight & activities, view **My Trips**, inspect **Payments**, export/import XML itineraries, or ask the **AI Assistant**.

## 19. How to Build the Application
```bash
mvn -B clean package
```
This produces `target/travel-assistant-0.0.1-SNAPSHOT.jar`.

## 20. How to Run Tests
Tests run against `travel_assistant_test` (configured in `src/test/resources/application-test.properties`, overrideable via `TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD`):
```bash
mvn -B test
```

## 21. Production Configuration
- Set `APP_SEED_DEMO_USERS=false` so default demo accounts are never created.
- Set `COOKIE_SECURE=true` when serving over HTTPS.
- Set `CORS_ALLOWED_ORIGINS` to your exact production domain.
- Use a strong, randomly generated `APP_CRYPTO_KEY` (32+ characters) and store all secrets in your platform's secret manager.

## 22. Deployment and Hosting Instructions
Because Voyagix is a stateful Spring Boot + MySQL 8.0 application, **Docker-based PaaS** platforms such as **Render**, **Railway**, **Fly.io**, or **AWS ECS/EC2** are recommended (serverless platforms like Vercel/Netlify are not suitable for long-lived MySQL + Tomcat sessions).
1. Provision a managed MySQL 8.0 database.
2. Deploy using the included `Dockerfile`.
3. Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_CRYPTO_KEY`, `CORS_ALLOWED_ORIGINS`, `COOKIE_SECURE=true`, and `APP_SEED_DEMO_USERS=false`.
4. Point the platform health check to `GET /api/public/health`.

## 23. Troubleshooting & Common Errors
- **`APP_CRYPTO_KEY must be configured with at least 16 characters`**: Ensure `APP_CRYPTO_KEY` is exported in your environment or `.env` file.
- **MySQL connection refused**: Verify MySQL 8.0 is running on port `3306` and `DB_PASSWORD` matches.
- **403 Forbidden on POST/PATCH/DELETE**: Ensure cookies are enabled; the SPA automatically reads `XSRF-TOKEN` and sends `X-XSRF-TOKEN`.

## 24. Security Information
See [SECURITY.md](SECURITY.md) for details on password hashing, AES-256-GCM encryption, CSRF protection, rate limiting, and XXE prevention.

## 25. Future Enhancements
- Add Flyway/Liquibase versioned database migrations.
- Add pagination to public hotel/flight/activity search endpoints.
- Integrate a real payment gateway (e.g., Stripe/Razorpay) in place of simulated payments.

## 26. Contributing Guidelines
See [CONTRIBUTING.md](CONTRIBUTING.md).

## 27. License Information
No license has been specified by the repository owner. All rights reserved unless a `LICENSE` file is added by the owner.

## 28. Author Information
Project owner / maintainer details are left to be filled in by the repository owner.
