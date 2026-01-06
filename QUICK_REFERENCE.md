# ⚡ QUICK REFERENCE GUIDE

A rapid reference for developers working with the Cloud Load Testing Platform.

---

## 🎯 Quick Commands

### Start Everything
```bash
# Terminal 1 - Database
sudo systemctl start postgresql

# Terminal 2 - Backend
cd backend && ./mvnw spring-boot:run

# Terminal 3 - Frontend
cd cloud-simulator-ui && npm run dev
```

### URLs
- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:8080/api
- **Health Check**: http://localhost:8080/api/health

---

## 🔑 Key Concepts

### Test Modes
| Mode | Description | HTTP Calls? | Use Case |
|------|-------------|-------------|----------|
| **SIMULATION** | Performance modeling | ❌ No | Capacity planning |
| **REAL_TIME** | Actual load testing | ✅ Yes | Real testing |

### Test Types
| Type | Behavior | RPS Pattern |
|------|----------|-------------|
| **LOAD** | Constant | Flat line |
| **STRESS** | Gradual increase | Rising slope |
| **SPIKE** | Sudden burst | Spike pattern |

### Roles & Permissions
| Role | Run Tests | View All | Manage Users |
|------|-----------|----------|--------------|
| **ADMIN** | ✅ | ✅ | ✅ |
| **TESTER** | ✅ | ❌ | ❌ |
| **VIEWER** | ❌ | ❌ | ❌ |

---

## 📡 API Cheat Sheet

### Authentication
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@ex.com","password":"123456","role":"TESTER"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'
```

### Run Test
```bash
# Set token
TOKEN="your-jwt-token"

# Simulation test
curl -X POST http://localhost:8080/api/tests/run \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "mode":"SIMULATION",
    "testType":"LOAD",
    "requestsPerSecond":20,
    "durationSeconds":60,
    "vmCpuCores":4,
    "vmMemoryMB":4096
  }'

# Real-time test
curl -X POST http://localhost:8080/api/tests/run \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "mode":"REAL_TIME",
    "testType":"LOAD",
    "applicationUrl":"https://httpbin.org/get",
    "requestsPerSecond":10,
    "durationSeconds":30,
    "vmCpuCores":4,
    "vmMemoryMB":4096
  }'
```

### Get Results
```bash
# My tests
curl http://localhost:8080/api/tests/my \
  -H "Authorization: Bearer $TOKEN"

# Specific result
curl http://localhost:8080/api/tests/1/result \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🗂️ Project Structure Quick Map

```
backend/
├── controller/          → REST endpoints
├── service/            → Business logic
│   ├── LoadTestService.java    (Main orchestrator)
│   └── AuthService.java        (Authentication)
├── engine/             → Load testing engines
│   ├── RealTimeLoadEngine.java  (HTTP requests)
│   └── SimulationEngine.java    (Simulation)
├── entity/             → Database models
├── repository/         → Data access
├── security/           → JWT & RBAC
└── dto/                → API contracts

frontend/
├── pages/              → Route components
│   ├── DashboardPageNew.tsx
│   ├── TestConfigPageNew.tsx
│   └── ResultsPageNew.tsx
├── services/           → API clients
│   ├── api.ts          (Axios setup)
│   └── testService.ts  (Test APIs)
├── components/         → Reusable UI
└── types/              → TypeScript types
```

---

## 🔧 Common Tasks

### Add New Endpoint
1. Create DTO in `dto/`
2. Add method in Service
3. Add endpoint in Controller
4. Update SecurityConfig if needed
5. Document in API_CONTRACT.md

### Add New Test Type
1. Update `TestType` enum in `TestRun.java`
2. Implement logic in `RealTimeLoadEngine.java`
3. Update `SimulationEngine.java`
4. Update frontend enum in `api.types.ts`
5. Update UI in `TestConfigPageNew.tsx`

### Add New Metric
1. Add field to `TestResult` entity
2. Update `LoadTestResult` DTO
3. Update `LoadTestService` aggregation
4. Update frontend `TestResultResponse`
5. Display in `ResultsPageNew.tsx`

---

## 🐛 Debug Snippets

### Check Database Tables
```sql
\c cloudloadtest
\dt
SELECT * FROM users;
SELECT * FROM test_runs ORDER BY started_at DESC LIMIT 10;
```

### View Logs
```bash
# Backend logs (if configured)
tail -f logs/application.log

# Or check console output
```

### Test JWT Token
```bash
# Decode JWT (online tool or):
echo "YOUR_TOKEN" | cut -d'.' -f2 | base64 -d | jq
```

### Reset Database
```sql
TRUNCATE TABLE request_metrics CASCADE;
TRUNCATE TABLE test_results CASCADE;
TRUNCATE TABLE test_runs CASCADE;
TRUNCATE TABLE users CASCADE;
TRUNCATE TABLE roles CASCADE;
```

---

## 📊 Metric Calculations

### Success Rate
```
successRate = (successfulRequests / totalRequests) * 100
```

### Percentiles
- **P50 (Median)**: 50% of requests are faster
- **P95**: 95% of requests are faster
- **P99**: 99% of requests are faster

### Response Time
Measured in milliseconds (ms) from request start to response received.

### Throughput (RPS)
```
actualRps = totalRequests / (durationMs / 1000)
```

---

## 🎨 Frontend State Management

### Auth State
```typescript
// Check authentication
authService.isAuthenticated()

// Get current user
authService.getCurrentUser()

// Check role
authService.hasRole('ADMIN')
```

### Test Service
```typescript
// Run test
await testService.runTest(config)

// Poll for updates
const cleanup = await testService.pollTestStatus(testId, (test) => {
  console.log('Status:', test.status)
})
```

---

## ⚙️ Configuration Quick Reference

### Backend Ports
- **Default**: 8080
- **Change**: `server.port` in `application.yml`

### Database Connection
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudloadtest
    username: postgres
    password: postgres
```

### JWT Settings
```yaml
jwt:
  secret: YOUR_SECRET_KEY
  expiration: 86400000  # 24 hours
```

### Load Test Limits
```yaml
loadtest:
  max-rps: 1000
  max-duration: 3600
  thread-pool-size: 100
```

---

## 🔍 Troubleshooting Quick Fixes

### "Cannot connect to database"
```bash
sudo systemctl status postgresql
psql -U postgres
```

### "Port already in use"
```bash
lsof -i :8080
kill -9 <PID>
```

### "CORS error in browser"
Check `SecurityConfig.java` CORS configuration.

### "JWT expired"
Re-login to get new token (24h expiry).

### "Permission denied"
Check user role and endpoint `@PreAuthorize` annotation.

---

## 📚 Key Files Reference

### Backend
- **Main**: `LoadTestApplication.java`
- **Security**: `SecurityConfig.java`
- **Test Logic**: `LoadTestService.java`
- **Real-Time Engine**: `RealTimeLoadEngine.java`
- **Config**: `application.yml`

### Frontend
- **Main**: `App.tsx`
- **Routes**: `routes/index.tsx`
- **API Setup**: `services/api.ts`
- **Test Config**: `pages/TestConfigPageNew.tsx`
- **Dashboard**: `pages/DashboardPageNew.tsx`
- **Results**: `pages/ResultsPageNew.tsx`

---

## 🚀 Performance Tips

### Backend
- Increase JVM heap: `-Xmx4g -Xms2g`
- Tune thread pool: `loadtest.thread-pool-size`
- Enable connection pooling
- Add database indexes

### Frontend
- Use React.memo for expensive components
- Implement pagination for large lists
- Debounce API calls
- Use lazy loading

### Database
- Create indexes on frequently queried columns:
```sql
CREATE INDEX idx_test_runs_user_id ON test_runs(user_id);
CREATE INDEX idx_test_runs_status ON test_runs(status);
CREATE INDEX idx_test_runs_started_at ON test_runs(started_at);
```

---

## 📦 Build & Deploy

### Development
```bash
# Backend
cd backend && ./mvnw spring-boot:run

# Frontend
cd cloud-simulator-ui && npm run dev
```

### Production Build
```bash
# Backend JAR
cd backend && ./mvnw clean package
java -jar target/loadtest-backend-1.0.0.jar

# Frontend
cd cloud-simulator-ui && npm run build
# Serve 'dist/' folder with Nginx or similar
```

---

## 🧪 Test Data

### Sample User
```json
{
  "username": "tester",
  "email": "tester@example.com",
  "password": "Test@123",
  "role": "TESTER"
}
```

### Sample Test Config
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

---

## 📞 Quick Links

- **Platform README**: [PLATFORM_README.md](./PLATFORM_README.md)
- **API Contract**: [API_CONTRACT.md](./API_CONTRACT.md)
- **Deployment Guide**: [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md)
- **GitHub**: (your-repo-url)

---

**Version**: 1.0  
**Last Updated**: January 5, 2026
