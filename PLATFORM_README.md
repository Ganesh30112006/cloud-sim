# 🚀 Cloud Simulation & Real-Time Load Testing Platform

A **production-grade, full-stack application** for cloud simulation and real-time load testing with role-based access control, built with **Spring Boot** and **React**.

---

## 📋 Table of Contents

- [Features](#-features)
- [Architecture](#-architecture)
- [Technology Stack](#-technology-stack)
- [Quick Start](#-quick-start)
- [API Documentation](#-api-documentation)
- [Security & RBAC](#-security--rbac)
- [Testing Modes](#-testing-modes)
- [Database Schema](#-database-schema)

---

## ✨ Features

### **Core Capabilities**
- ✅ **Dual Testing Modes**
  - **Simulation Mode**: Performance modeling without HTTP calls
  - **Real-Time Mode**: Actual HTTP load injection
  
- ✅ **Test Types**
  - **Load Test**: Constant RPS for full duration
  - **Stress Test**: Gradually increasing load
  - **Spike Test**: Sudden burst pattern

- ✅ **Advanced Metrics**
  - Response time (min, max, avg, median, P95, P99)
  - Success/failure rate tracking
  - Actual throughput (RPS)
  - VM resource utilization (CPU, Memory)

### **Security & Access Control**
- 🔐 JWT-based authentication
- 👥 Role-Based Access Control (RBAC)
  - **ADMIN**: Full system access
  - **TESTER**: Run tests, view own results
  - **VIEWER**: Read-only access

### **User Experience**
- 📊 Real-time dashboard with KPIs
- 📈 Comprehensive result visualization
- 🎯 Dynamic test configuration
- 🔄 Live test status updates

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    FRONTEND (React)                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │  Dashboard   │  │ Test Config  │  │   Results    │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
│           │                │                 │              │
│           └────────────────┴─────────────────┘              │
│                         │                                   │
│                    Axios HTTP Client                        │
└─────────────────────────────────────────────────────────────┘
                            │
                     JWT Bearer Token
                            │
┌─────────────────────────────────────────────────────────────┐
│                  BACKEND (Spring Boot)                      │
│  ┌────────────────────────────────────────────────────┐    │
│  │           Spring Security + JWT Filter             │    │
│  └────────────────────────────────────────────────────┘    │
│          │                                                  │
│  ┌───────┴─────────┬──────────────┬────────────────┐      │
│  │  Auth Service   │ Test Service │  User Service  │      │
│  └─────────────────┴──────────────┴────────────────┘      │
│          │                    │                            │
│  ┌───────┴────────────────────┴──────────┐                │
│  │         LoadTestService               │                │
│  │  ┌──────────────┐  ┌────────────────┐ │                │
│  │  │ Real-Time    │  │  Simulation    │ │                │
│  │  │ Load Engine  │  │  Engine        │ │                │
│  │  └──────────────┘  └────────────────┘ │                │
│  └───────────────────────────────────────┘                │
│                      │                                      │
│  ┌──────────────────┴─────────────────────────┐           │
│  │  JPA Repositories                          │           │
│  │  (User, Role, TestRun, TestResult, Metrics)│           │
│  └────────────────────────────────────────────┘           │
└─────────────────────────────────────────────────────────────┘
                            │
                      PostgreSQL DB
                            │
┌─────────────────────────────────────────────────────────────┐
│              EXISTING SIMULATOR CORE                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ Cloudlet     │  │     VM       │  │ Datacenter   │     │
│  │ Broker       │  │ LoadGen      │  │   Metrics    │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
```

---

## 🛠️ Technology Stack

### **Backend**
- **Java 17+**
- **Spring Boot 3.2.x**
  - Spring Web
  - Spring Security
  - Spring Data JPA
- **JWT** (io.jsonwebtoken)
- **PostgreSQL**
- **Maven**

### **Frontend**
- **React 18** with TypeScript
- **Tailwind CSS**
- **Vite**
- **Axios**
- **React Router**
- **Recharts** (for visualizations)

---

## 🚀 Quick Start

### **Prerequisites**
- Java 17+
- Node.js 18+
- PostgreSQL 14+
- Maven 3.8+

### **1. Database Setup**
```sql
CREATE DATABASE cloudloadtest;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE cloudloadtest TO postgres;
```

### **2. Backend Setup**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080`

### **3. Frontend Setup**
```bash
cd cloud-simulator-ui
npm install
npm run dev
```

Frontend runs on: `http://localhost:5173`

### **4. Initial User**
Register via the UI or use the API:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@example.com",
    "password": "admin123",
    "role": "ADMIN"
  }'
```

---

## 📡 API Documentation

### **Authentication**

#### **POST** `/api/auth/login`
```json
{
  "username": "tester",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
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

#### **POST** `/api/auth/register`
```json
{
  "username": "newuser",
  "email": "user@example.com",
  "password": "password123",
  "role": "TESTER"
}
```

---

### **Load Testing**

#### **POST** `/api/tests/run`
**Headers:** `Authorization: Bearer <token>`

**Request:**
```json
{
  "mode": "REAL_TIME",
  "testType": "LOAD",
  "applicationUrl": "https://example.com/api",
  "requestsPerSecond": 50,
  "durationSeconds": 60,
  "stepValue": 0,
  "vmCpuCores": 4,
  "vmMemoryMB": 4096
}
```

**Response:**
```json
{
  "success": true,
  "message": "Test started successfully",
  "data": {
    "id": 1,
    "username": "tester",
    "mode": "REAL_TIME",
    "testType": "LOAD",
    "status": "RUNNING",
    "startedAt": "2026-01-05T10:30:00",
    ...
  }
}
```

#### **GET** `/api/tests/my`
Get current user's tests

#### **GET** `/api/tests/all` _(ADMIN only)_
Get all tests

#### **GET** `/api/tests/{testId}/result`
Get detailed test results

---

## 🔐 Security & RBAC

### **Role Permissions Matrix**

| Feature                | ADMIN | TESTER | VIEWER |
|------------------------|-------|--------|--------|
| Manage Users           | ✅    | ❌     | ❌     |
| Run Real Tests         | ✅    | ✅     | ❌     |
| Run Simulations        | ✅    | ✅     | ❌     |
| View All Results       | ✅    | ❌     | ❌     |
| View Own Results       | ✅    | ✅     | ✅     |

### **Security Features**
- JWT tokens expire after 24 hours
- Password encryption with BCrypt
- CORS configuration for frontend
- Rate limiting on real-time tests
- URL validation for real-time mode

---

## 🧪 Testing Modes

### **1. Simulation Mode**
- **Purpose**: Model performance behavior without HTTP calls
- **Use Case**: Capacity planning, architecture validation
- **Metrics**: Simulated response times based on VM capacity
- **Safety**: No external traffic generated

### **2. Real-Time Mode**
- **Purpose**: Actual load testing with HTTP requests
- **Use Case**: Performance testing, stress testing
- **Metrics**: Real response times, status codes, failures
- **Safety**: 
  - URL validation required
  - Rate limits enforced
  - Admin configuration for max RPS

---

## 🗄️ Database Schema

```sql
-- Users and Roles
users (id, username, email, password, enabled, created_at, updated_at)
roles (id, name, description)
user_roles (user_id, role_id)

-- Test Runs
test_runs (
  id, user_id, mode, test_type, 
  application_url, requests_per_second, duration_seconds,
  vm_cpu_cores, vm_memory_mb,
  status, started_at, completed_at,
  total_requests, successful_requests, failed_requests,
  average_response_time, throughput, error_message
)

-- Test Results (Aggregated Metrics)
test_results (
  id, test_run_id,
  total_requests, successful_requests, failed_requests,
  avg_response_time, min_response_time, max_response_time,
  median_response_time, p95_response_time, p99_response_time,
  actual_rps,
  avg_cpu_utilization, avg_memory_utilization,
  peak_cpu_utilization, peak_memory_utilization
)

-- Request Metrics (Individual Requests)
request_metrics (
  id, test_run_id, timestamp,
  response_time, status_code, success,
  error_message, current_rps,
  cpu_utilization, memory_utilization
)
```

---

## 📦 Project Structure

```
cloud-simulator/
├── backend/                          # Spring Boot Backend
│   ├── src/main/java/com/cloudsim/loadtest/
│   │   ├── config/                   # Security, CORS configs
│   │   ├── controller/               # REST Controllers
│   │   ├── dto/                      # Data Transfer Objects
│   │   ├── engine/                   # Load engines
│   │   │   ├── RealTimeLoadEngine.java
│   │   │   └── SimulationEngine.java
│   │   ├── entity/                   # JPA Entities
│   │   ├── repository/               # Data Repositories
│   │   ├── security/                 # JWT, UserPrincipal
│   │   └── service/                  # Business Logic
│   └── src/main/resources/
│       └── application.yml
│
├── cloud-simulator-ui/               # React Frontend
│   ├── src/
│   │   ├── components/               # Reusable UI Components
│   │   ├── pages/                    # Page Components
│   │   │   ├── DashboardPageNew.tsx
│   │   │   ├── TestConfigPageNew.tsx
│   │   │   └── ResultsPageNew.tsx
│   │   ├── services/                 # API Services
│   │   │   ├── api.ts
│   │   │   └── testService.ts
│   │   ├── types/                    # TypeScript Types
│   │   └── App.tsx
│   └── package.json
│
└── src/simulator/                    # Original Simulator Core
    ├── cloudlet/, vm/, datacenter/
    ├── broker/, load/, metrics/
    └── service/
```

---

## 🎯 Key Implementation Details

### **Real-Time Load Engine**
- Uses Java `HttpClient` for non-blocking requests
- Thread pool executor for concurrent requests
- Precise RPS control with sleep intervals
- Captures response times, status codes, errors
- Calculates percentiles (P50, P95, P99)

### **Simulation Engine**
- Integrates existing simulator core
- Simulates response times based on VM capacity
- Models CPU/Memory utilization
- No external HTTP calls
- Fast execution

### **Authentication Flow**
1. User submits credentials
2. Backend validates with Spring Security
3. JWT token generated and returned
4. Frontend stores token in localStorage
5. Token attached to all subsequent requests
6. Backend validates token on each request

---

## 🔧 Configuration

### **Backend** (`application.yml`)
```yaml
jwt:
  secret: <your-secret-key>
  expiration: 86400000  # 24 hours

loadtest:
  max-rps: 1000
  max-duration: 3600
  thread-pool-size: 100
  request-timeout: 30000
```

### **Frontend** (`.env`)
```bash
VITE_API_URL=http://localhost:8080/api
```

---

## 📝 License

MIT License - See LICENSE file for details

---

## 👥 Contributors

Built by a senior full-stack architect specializing in cloud systems and load testing platforms.

---

## 🆘 Support

For issues and questions, please open a GitHub issue or contact the development team.

---

**Built with ❤️ using Spring Boot, React, and Cloud Simulation Technology**
