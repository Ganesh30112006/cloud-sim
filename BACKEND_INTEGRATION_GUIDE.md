# Backend Integration Guide

## Overview

This guide explains how to integrate the React frontend with the Spring Boot backend for the Cloud Load Testing Platform.

## 🎯 What Was Built

### Backend (Spring Boot)
- **Authentication**: JWT-based login/registration
- **RBAC**: Three roles (ADMIN, TESTER, VIEWER)
- **Load Testing Engine**: Real HTTP request execution
- **Test Types**: LOAD, STRESS, SPIKE
- **Database**: PostgreSQL for persistent storage
- **REST API**: Comprehensive endpoints for all operations

### Frontend Updates
- **Real-Time Mode Toggle**: Enable/disable actual HTTP testing
- **URL Input Field**: Target application URL
- **Backend API Integration**: Services updated to call backend
- **Token Management**: JWT storage and header injection

## 🚀 Getting Started

### 1. Database Setup

Install PostgreSQL and create database:

```bash
# Using psql
psql -U postgres
CREATE DATABASE cloudloadtest;
\q
```

### 2. Backend Configuration

Edit `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudloadtest
    username: postgres
    password: YOUR_PASSWORD
```

### 3. Start Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will run on `http://localhost:8080/api`

### 4. Start Frontend

```bash
cd cloud-simulator-ui
npm install
npm run dev
```

Frontend will run on `http://localhost:5173`

## 📡 API Endpoints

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

**Response:**
```json
{
  "token": "eyJhbGci...",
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

#### Run Test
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

**Response:**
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

#### Get Test Results
```http
GET /results/{testId}
Authorization: Bearer <token>
```

## 🔐 Authentication Flow

1. **User Login**: Frontend calls `/auth/login`
2. **Token Received**: Backend returns JWT token
3. **Token Storage**: Frontend stores token in localStorage
4. **Authenticated Requests**: Token sent in Authorization header
5. **Token Validation**: Backend validates JWT on each request

## 🎨 Frontend Integration

### Service Layer

#### authService.ts
- `login(credentials)`: Authenticate user
- `register(username, email, password)`: Register new user
- `logout()`: Clear authentication

#### simulatorService.ts
- `runSimulation(config)`: Run test (real-time or mock)
- `getTestResults(testId)`: Get result details
- `getMyTests()`: Get user's test history

### Real-Time Mode

When real-time mode is enabled:

1. User toggles "Enable Real Application Testing"
2. Application URL input field appears
3. User enters target URL (e.g., `https://example.com/api`)
4. On "Run Simulation":
   - Frontend sends config to backend
   - Backend executes real HTTP requests
   - Results stored in database
   - Frontend polls for completion

### Mock Mode

When real-time mode is disabled:
- Uses client-side simulation
- No actual HTTP requests sent
- Good for demos and development

## 📊 Data Flow

### Test Execution Flow

```
User Input (Frontend)
  ↓
TestConfigPage
  ↓
simulatorService.runSimulation()
  ↓
Backend API: POST /tests/run
  ↓
LoadInjectionEngine
  ↓
Real HTTP Requests → Target URL
  ↓
Metrics Collection
  ↓
Database Storage
  ↓
Frontend Polling: GET /results/{testId}
  ↓
ResultsPage Display
```

## 🔧 Configuration Options

### Backend Limits

Edit `application.yml`:

```yaml
loadtest:
  max-rps: 1000              # Max requests per second
  max-duration: 3600         # Max test duration (seconds)
  allowed-domains:           # Whitelisted domains
    - localhost
    - 127.0.0.1
    - your-domain.com
  thread-pool-size: 100      # Concurrent threads
  request-timeout: 30000     # Request timeout (ms)
```

### Frontend API URL

Create `.env.local`:

```env
VITE_API_URL=http://localhost:8080/api
```

## 🛡️ Security Features

1. **JWT Tokens**: 24-hour expiration
2. **Password Hashing**: BCrypt strength 12
3. **CORS**: Configured for localhost origins
4. **Domain Whitelist**: Only approved domains can be tested
5. **Rate Limiting**: Configurable max RPS
6. **Role-Based Access**: Endpoint protection by role

## 🎭 Default Users

| Username | Password   | Role    | Can Run Tests |
|----------|------------|---------|---------------|
| admin    | admin123   | ADMIN   | ✅            |
| tester   | tester123  | TESTER  | ✅            |
| viewer   | viewer123  | VIEWER  | ❌            |

**⚠️ Change passwords in production!**

## 🧪 Testing the Integration

### 1. Test Authentication

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 2. Test Load Execution

```bash
TOKEN="your-jwt-token-here"

curl -X POST http://localhost:8080/api/tests/run \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "testType": "LOAD",
    "applicationUrl": "http://localhost:8080/api/health",
    "requestsPerSecond": 5,
    "durationSeconds": 30
  }'
```

### 3. Check Results

```bash
curl http://localhost:8080/api/results/1 \
  -H "Authorization: Bearer $TOKEN"
```

## 📝 Frontend Usage

### Basic Flow

1. **Login**: Navigate to `/login`, enter credentials
2. **Configure Test**: Go to `/config`
   - Enable "Real Application Testing"
   - Enter target URL
   - Set RPS and duration
3. **Run Test**: Click "Run Simulation"
4. **View Results**: Redirected to `/results`
   - See real-time metrics
   - Response time charts
   - Success/failure rates

### Example Configuration

```
Test Type: Load
Requests Per Second: 20
Duration: 60 seconds
Real-Time Mode: ✅ Enabled
Application URL: https://jsonplaceholder.typicode.com/posts
```

## 🐛 Troubleshooting

### Backend won't start
- Check PostgreSQL is running
- Verify database credentials
- Ensure port 8080 is available

### Frontend can't connect
- Check backend is running on port 8080
- Verify CORS settings in SecurityConfig
- Check browser console for errors

### Authentication fails
- Clear localStorage: `localStorage.clear()`
- Check JWT token expiration
- Verify user credentials

### Test execution fails
- Check target URL is accessible
- Verify domain is in allowed-domains list
- Check RPS is within limits
- Review backend logs

## 📚 Additional Resources

- [Backend README](../backend/README.md) - Detailed backend documentation
- [API Documentation](#) - Full API reference (generate with Swagger)
- [Architecture Diagram](#) - System design overview

## 🚀 Production Deployment

1. **Set Strong JWT Secret**:
   ```bash
   export JWT_SECRET=your-very-long-secret-key-here
   ```

2. **Use Production Database**:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://prod-db:5432/cloudloadtest
       username: prod_user
       password: ${DB_PASSWORD}
   ```

3. **Enable HTTPS**:
   ```yaml
   server:
     ssl:
       enabled: true
       key-store: classpath:keystore.p12
       key-store-password: ${KEYSTORE_PASSWORD}
   ```

4. **Build Frontend**:
   ```bash
   npm run build
   # Deploy dist/ folder to web server
   ```

5. **Change Default Passwords**: Update all default user passwords

6. **Configure Allowed Domains**: Restrict to approved domains only

## 📞 Support

For issues or questions:
- Check backend logs: `backend/logs/application.log`
- Check frontend console: Browser DevTools
- Review this guide carefully
- Test with default users first

---

**Congratulations!** Your Cloud Load Testing Platform is now fully integrated and ready to use! 🎉
