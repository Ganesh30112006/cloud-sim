# 🔌 API CONTRACT SPECIFICATION

## Base URL
```
http://localhost:8080/api
```

## Authentication
All protected endpoints require JWT Bearer token in Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 📋 ENDPOINTS

### 1. Authentication

#### POST `/auth/login`
**Description**: Authenticate user and receive JWT token

**Access**: Public

**Request Body**:
```json
{
  "username": "string",     // Required, 3-50 chars
  "password": "string"      // Required, min 6 chars
}
```

**Success Response** (200):
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "type": "Bearer",
    "id": 1,
    "username": "tester",
    "email": "tester@example.com",
    "roles": ["TESTER"]
  }
}
```

**Error Response** (401):
```json
{
  "success": false,
  "message": "Invalid credentials"
}
```

---

#### POST `/auth/register`
**Description**: Register new user

**Access**: Public

**Request Body**:
```json
{
  "username": "string",     // Required, 3-50 chars, unique
  "email": "string",        // Required, valid email, unique
  "password": "string",     // Required, min 6 chars
  "role": "string"          // Optional, default: "TESTER"
                            // Values: "ADMIN", "TESTER", "VIEWER"
}
```

**Success Response** (200):
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "type": "Bearer",
    "id": 2,
    "username": "newuser",
    "email": "newuser@example.com",
    "roles": ["TESTER"]
  }
}
```

**Error Response** (400):
```json
{
  "success": false,
  "message": "Username already exists"
}
```

---

### 2. Load Testing

#### POST `/tests/run`
**Description**: Execute a new load test

**Access**: ADMIN, TESTER

**Request Body**:
```json
{
  "mode": "SIMULATION | REAL_TIME",           // Required
  "testType": "LOAD | STRESS | SPIKE",        // Required
  "applicationUrl": "string",                  // Required for REAL_TIME
  "requestsPerSecond": number,                 // Required, 1-1000
  "durationSeconds": number,                   // Required, 1-3600
  "stepValue": number,                         // Optional, for STRESS test
  "vmCpuCores": number,                        // Required, 1-32
  "vmMemoryMB": number                         // Required, 512-65536
}
```

**Example - Simulation Mode**:
```json
{
  "mode": "SIMULATION",
  "testType": "LOAD",
  "requestsPerSecond": 20,
  "durationSeconds": 60,
  "vmCpuCores": 4,
  "vmMemoryMB": 4096
}
```

**Example - Real-Time Mode**:
```json
{
  "mode": "REAL_TIME",
  "testType": "STRESS",
  "applicationUrl": "https://api.example.com/endpoint",
  "requestsPerSecond": 10,
  "durationSeconds": 120,
  "stepValue": 5,
  "vmCpuCores": 8,
  "vmMemoryMB": 8192
}
```

**Success Response** (200):
```json
{
  "success": true,
  "message": "Test started successfully",
  "data": {
    "id": 1,
    "username": "tester",
    "mode": "REAL_TIME",
    "testType": "LOAD",
    "applicationUrl": "https://api.example.com/endpoint",
    "requestsPerSecond": 20,
    "durationSeconds": 60,
    "stepValue": null,
    "vmCpuCores": 4,
    "vmMemoryMB": 4096,
    "status": "RUNNING",
    "startedAt": "2026-01-05T10:30:00.000Z",
    "completedAt": null,
    "totalRequests": null,
    "successfulRequests": null,
    "failedRequests": null,
    "averageResponseTime": null,
    "throughput": null,
    "errorMessage": null
  }
}
```

**Error Response** (403):
```json
{
  "success": false,
  "message": "Access denied"
}
```

**Validation Error** (400):
```json
{
  "success": false,
  "message": "Application URL is required for real-time mode"
}
```

---

#### GET `/tests/my`
**Description**: Get current user's test runs

**Access**: Authenticated users

**Success Response** (200):
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "username": "tester",
      "mode": "REAL_TIME",
      "testType": "LOAD",
      "applicationUrl": "https://api.example.com",
      "requestsPerSecond": 20,
      "durationSeconds": 60,
      "vmCpuCores": 4,
      "vmMemoryMB": 4096,
      "status": "COMPLETED",
      "startedAt": "2026-01-05T10:30:00.000Z",
      "completedAt": "2026-01-05T10:31:00.000Z",
      "totalRequests": 1200,
      "successfulRequests": 1195,
      "failedRequests": 5,
      "averageResponseTime": 45.3,
      "throughput": 19.92,
      "errorMessage": null
    }
  ]
}
```

---

#### GET `/tests/all`
**Description**: Get all test runs (ADMIN only)

**Access**: ADMIN

**Success Response** (200):
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "username": "tester",
      "mode": "SIMULATION",
      "testType": "LOAD",
      ...
    },
    {
      "id": 2,
      "username": "admin",
      "mode": "REAL_TIME",
      "testType": "STRESS",
      ...
    }
  ]
}
```

**Error Response** (403):
```json
{
  "success": false,
  "message": "Access denied"
}
```

---

#### GET `/tests/{testId}/result`
**Description**: Get detailed test result

**Access**: Authenticated (own tests) or ADMIN (all tests)

**Success Response** (200):
```json
{
  "success": true,
  "data": {
    "id": 1,
    "testRunId": 1,
    "totalRequests": 1200,
    "successfulRequests": 1195,
    "failedRequests": 5,
    "successRate": 99.58,
    "avgResponseTime": 45.3,
    "minResponseTime": 12.5,
    "maxResponseTime": 234.7,
    "medianResponseTime": 42.1,
    "p95ResponseTime": 87.3,
    "p99ResponseTime": 156.8,
    "actualRps": 19.92,
    "avgCpuUtilization": 45.2,
    "avgMemoryUtilization": 32.8,
    "peakCpuUtilization": 78.4,
    "peakMemoryUtilization": 54.6,
    "errorMessage": null
  }
}
```

**Error Response** (404):
```json
{
  "success": false,
  "message": "Test result not found"
}
```

---

### 3. Health Check

#### GET `/health`
**Description**: Service health check

**Access**: Public

**Success Response** (200):
```json
{
  "success": true,
  "data": {
    "status": "UP",
    "service": "Cloud Load Testing Platform",
    "version": "1.0.0"
  }
}
```

---

## 📊 Data Models

### TestMode
```typescript
enum TestMode {
  SIMULATION,  // No HTTP calls, simulated metrics
  REAL_TIME    // Actual HTTP requests
}
```

### TestType
```typescript
enum TestType {
  LOAD,   // Constant RPS
  STRESS, // Gradual increase
  SPIKE   // Burst pattern
}
```

### TestStatus
```typescript
enum TestStatus {
  PENDING,   // Not started
  RUNNING,   // In progress
  COMPLETED, // Finished successfully
  FAILED,    // Error occurred
  CANCELLED  // Manually stopped
}
```

---

## 🔒 Security Notes

1. **JWT Expiration**: Tokens expire after 24 hours
2. **Password Requirements**: Minimum 6 characters
3. **Rate Limiting**: Max 1000 RPS for real-time tests
4. **URL Validation**: Must start with http:// or https://
5. **Role Enforcement**: Controllers use `@PreAuthorize` annotations

---

## 🧪 Testing Examples

### cURL Examples

**Login**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "tester",
    "password": "password123"
  }'
```

**Run Test**:
```bash
curl -X POST http://localhost:8080/api/tests/run \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "mode": "SIMULATION",
    "testType": "LOAD",
    "requestsPerSecond": 50,
    "durationSeconds": 30,
    "vmCpuCores": 4,
    "vmMemoryMB": 4096
  }'
```

**Get My Tests**:
```bash
curl -X GET http://localhost:8080/api/tests/my \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**Get Test Result**:
```bash
curl -X GET http://localhost:8080/api/tests/1/result \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## ⚠️ Error Codes

| Status Code | Meaning |
|-------------|---------|
| 200 | Success |
| 400 | Bad Request (validation error) |
| 401 | Unauthorized (invalid/missing token) |
| 403 | Forbidden (insufficient permissions) |
| 404 | Not Found |
| 500 | Internal Server Error |

---

## 🔄 Polling for Test Status

For tests in `RUNNING` or `PENDING` status, poll every 2-3 seconds:

```javascript
const pollTestStatus = async (testId) => {
  const interval = setInterval(async () => {
    const tests = await fetch('/api/tests/my', {
      headers: { 'Authorization': 'Bearer ' + token }
    }).then(r => r.json());
    
    const test = tests.data.find(t => t.id === testId);
    
    if (test.status === 'COMPLETED' || test.status === 'FAILED') {
      clearInterval(interval);
      // Load detailed results
    }
  }, 2000);
};
```

---

## 📝 Notes

- All timestamps are in ISO 8601 format (UTC)
- All numeric values for metrics are in milliseconds unless specified
- RPS (Requests Per Second) values are floating-point numbers
- Utilization percentages range from 0-100

---

**Last Updated**: January 5, 2026
