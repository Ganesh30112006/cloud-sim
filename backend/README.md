# Cloud Load Testing Backend

Production-grade Spring Boot backend for Cloud Simulation & Real-Time Load Testing Platform.

## Features

- **JWT Authentication**: Secure token-based authentication
- **Role-Based Access Control (RBAC)**: Three roles with different permissions
  - ADMIN: Full system access including user management
  - TESTER: Can run tests and view own results
  - VIEWER: Read-only access to own results
- **Real-Time Load Injection**: Execute actual HTTP requests to target URLs
- **Multiple Test Types**:
  - LOAD: Constant RPS for full duration
  - STRESS: Gradually increase RPS
  - SPIKE: Sudden burst of traffic
- **Metrics Collection**: Detailed request-level and aggregated metrics
- **PostgreSQL Database**: Persistent storage for users, tests, and results

## Tech Stack

- Java 17
- Spring Boot 3.2.1
- Spring Security
- JWT (jsonwebtoken 0.12.3)
- JPA/Hibernate
- PostgreSQL
- Maven

## Prerequisites

- Java 17 or higher
- PostgreSQL 12+
- Maven 3.6+

## Setup

### 1. Database Setup

Create PostgreSQL database:

```sql
CREATE DATABASE cloudloadtest;
```

### 2. Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudloadtest
    username: postgres
    password: your_password
```

### 3. Build

```bash
mvn clean install
```

### 4. Run

```bash
mvn spring-boot:run
```

Or run the JAR:

```bash
java -jar target/loadtest-backend-1.0.0.jar
```

## API Endpoints

### Authentication

#### Login
```http
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "email": "admin@cloudsim.com",
  "roles": ["ADMIN", "TESTER"]
}
```

#### Register
```http
POST /auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "user@example.com",
  "password": "password123"
}
```

### Test Execution

#### Run Test (ADMIN/TESTER)
```http
POST /tests/run
Authorization: Bearer <token>
Content-Type: application/json

{
  "testType": "LOAD",
  "applicationUrl": "http://localhost:8080/api/health",
  "requestsPerSecond": 10,
  "durationSeconds": 60,
  "step": 5
}
```

Response:
```json
{
  "testId": 1,
  "status": "PENDING",
  "message": "Test execution started"
}
```

#### Get My Tests
```http
GET /tests/my
Authorization: Bearer <token>
```

#### Get All Tests (ADMIN only)
```http
GET /tests/all
Authorization: Bearer <token>
```

#### Get Test by ID
```http
GET /tests/{id}
Authorization: Bearer <token>
```

### Results

#### Get Test Results
```http
GET /results/{testId}
Authorization: Bearer <token>
```

Response includes:
- Test configuration
- Aggregated metrics (total requests, success/failure, avg/min/max response time)
- Detailed request metrics (timestamp, response time, status code)

## Default Users

The application creates three default users:

| Username | Password   | Role    |
|----------|------------|---------|
| admin    | admin123   | ADMIN   |
| tester   | tester123  | TESTER  |
| viewer   | viewer123  | VIEWER  |

**⚠️ Change these passwords in production!**

## Configuration Options

### Load Testing Limits

Edit `application.yml`:

```yaml
loadtest:
  max-rps: 1000              # Maximum requests per second
  max-duration: 3600         # Maximum test duration (seconds)
  allowed-domains:           # Whitelisted domains
    - localhost
    - 127.0.0.1
    - example.com
  thread-pool-size: 100      # Concurrent request threads
  request-timeout: 30000     # Request timeout (ms)
```

### JWT Configuration

```yaml
jwt:
  secret: your-secret-key-here
  expiration: 86400000  # 24 hours
```

## Security Notes

1. **Domain Whitelisting**: Only allowed domains can be tested to prevent abuse
2. **Rate Limiting**: Max RPS is configurable by admin
3. **JWT Tokens**: Secure token-based authentication
4. **Password Hashing**: BCrypt with strength 12
5. **CORS**: Configured for frontend origins

## Architecture

```
backend/
├── config/           # Spring configuration
│   ├── SecurityConfig.java
│   └── DatabaseInitializer.java
├── controller/       # REST controllers
│   ├── AuthController.java
│   ├── TestController.java
│   └── ResultsController.java
├── dto/             # Data Transfer Objects
├── engine/          # Load injection engine
│   └── LoadInjectionEngine.java
├── entity/          # JPA entities
│   ├── User.java
│   ├── Role.java
│   ├── TestRun.java
│   └── RequestMetric.java
├── repository/      # Data access layer
├── security/        # Security components
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
└── service/         # Business logic
    ├── AuthService.java
    └── TestService.java
```

## Load Injection Engine

The `LoadInjectionEngine` executes real HTTP requests with configurable patterns:

- **Thread-safe**: Uses concurrent collections and atomic variables
- **Configurable**: RPS, duration, test type
- **Metrics**: Captures response time, status codes, success/failure
- **Graceful Shutdown**: Properly terminates thread pools

## Database Schema

### Users
- id, username, email, password, enabled, created_at, updated_at

### Roles
- id, name (ADMIN/TESTER/VIEWER), description

### TestRuns
- id, user_id, test_type, application_url, rps, duration, status
- total_requests, successful_requests, failed_requests
- avg/min/max response_time, throughput

### RequestMetrics
- id, test_run_id, timestamp, response_time, status_code, success

## Troubleshooting

### Database Connection Error
- Ensure PostgreSQL is running
- Check database credentials in `application.yml`

### JWT Signature Error
- Verify JWT secret is set correctly
- Token may be expired (24h default)

### Test Execution Failed
- Check target URL is accessible
- Verify domain is in allowed-domains list
- Check RPS and duration are within limits

## Production Deployment

1. Set strong JWT secret via environment variable:
   ```bash
   export JWT_SECRET=your-very-long-secret-key
   ```

2. Use production database credentials

3. Change default user passwords

4. Configure allowed domains restrictively

5. Set appropriate RPS limits

6. Enable SSL/TLS for HTTPS

## License

Academic/Educational Use
