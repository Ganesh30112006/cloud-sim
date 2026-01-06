# Cloud Simulation & Real-Time Load Testing Platform

A production-grade, full-stack platform for cloud simulation and real-time load testing, combining the power of CloudSim with real HTTP load injection capabilities.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18.x-blue.svg)](https://reactjs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-blue.svg)](https://www.typescriptlang.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-12%2B-blue.svg)](https://www.postgresql.org/)

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Node.js 16+

### 1. Database Setup

```bash
psql -U postgres
CREATE DATABASE cloudloadtest;
\q
```

### 2. Start Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on `http://localhost:8080/api`

### 3. Start Frontend

```bash
cd cloud-simulator-ui
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`

### 4. Login

- **Admin**: username: `admin`, password: `admin123`
- **Tester**: username: `tester`, password: `tester123`
- **Viewer**: username: `viewer`, password: `viewer123`

## ✨ Features

### 🔐 Authentication & Authorization
- JWT-based authentication
- Role-based access control (RBAC)
- Three user roles: ADMIN, TESTER, VIEWER
- Secure password hashing (BCrypt)

### 🧪 Load Testing
- **Real-Time Mode**: Send actual HTTP requests to real applications
- **Three Test Types**:
  - **LOAD**: Constant requests per second
  - **STRESS**: Gradually increasing load
  - **SPIKE**: Sudden traffic bursts
- Configurable RPS and duration
- Domain whitelisting for security

### 📊 Metrics & Analytics
- Real-time metrics collection
- Response time tracking
- Success/failure rates
- Throughput measurements
- Interactive charts and visualizations

### 🎯 Cloud Simulation
- VM load distribution
- Resource utilization tracking
- Scheduling policies
- Test result history

## 🏗️ Architecture

```
Frontend (React + TypeScript)
        ↓
    REST API (JWT)
        ↓
Backend (Spring Boot)
    ↓         ↓
Database   Load Engine
(PostgreSQL)    ↓
           Target URL
```

### Tech Stack

**Backend:**
- Spring Boot 3.2.1
- Spring Security
- JWT Authentication
- JPA/Hibernate
- PostgreSQL
- Maven

**Frontend:**
- React 18
- TypeScript
- Tailwind CSS
- Framer Motion
- Recharts
- Axios

## 📁 Project Structure

```
cloud-simulator/
├── backend/                    # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/cloudsim/loadtest/
│   │       ├── config/        # Security & DB config
│   │       ├── controller/    # REST endpoints
│   │       ├── dto/          # Data transfer objects
│   │       ├── engine/       # Load injection engine
│   │       ├── entity/       # JPA entities
│   │       ├── repository/   # Data access
│   │       ├── security/     # JWT & auth
│   │       └── service/      # Business logic
│   └── src/main/resources/
│       └── application.yml   # Configuration
│
├── cloud-simulator-ui/        # React frontend
│   ├── src/
│   │   ├── components/       # UI components
│   │   ├── pages/           # Page components
│   │   ├── services/        # API services
│   │   ├── store/           # State management
│   │   └── types/           # TypeScript types
│   └── package.json
│
└── docs/                     # Documentation
    ├── BACKEND_INTEGRATION_GUIDE.md
    ├── IMPLEMENTATION_SUMMARY.md
    └── IMPLEMENTATION_CHECKLIST.md
```

## 🎮 Usage

### 1. Configure a Test

1. Navigate to **Test Configuration**
2. Set test parameters:
   - Test Type (Load/Stress/Spike)
   - Requests Per Second
   - Duration
3. Enable **Real Application Testing**
4. Enter target URL
5. Click **Run Simulation**

### 2. View Results

- Real-time progress updates
- Response time charts
- Success/failure metrics
- VM load distribution

### 3. Manage Tests

- View test history
- Filter by status
- Export results
- Delete old tests

## 🔒 Security

- **Authentication**: JWT tokens with 24h expiration
- **Authorization**: Role-based endpoint protection
- **Password Security**: BCrypt hashing (strength 12)
- **Domain Whitelist**: Prevent unauthorized testing
- **Rate Limiting**: Configurable max RPS
- **CORS**: Configured for frontend origin

## 📊 API Endpoints

### Authentication
```
POST   /auth/login       - User login
POST   /auth/register    - User registration
```

### Tests
```
POST   /tests/run        - Execute load test
GET    /tests/my         - Get user's tests
GET    /tests/all        - Get all tests (admin)
GET    /tests/{id}       - Get specific test
```

### Results
```
GET    /results/{testId} - Get detailed results
```

## ⚙️ Configuration

### Backend (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudloadtest
    username: postgres
    password: your_password

loadtest:
  max-rps: 1000              # Max requests per second
  max-duration: 3600         # Max test duration (seconds)
  allowed-domains:           # Whitelisted domains
    - localhost
    - your-domain.com
```

### Frontend (`.env.local`)

```env
VITE_API_URL=http://localhost:8080/api
```

## 🧪 Testing

### Unit Tests
```bash
cd backend
mvn test
```

### Integration Tests
```bash
cd backend
mvn verify
```

### Frontend Tests
```bash
cd cloud-simulator-ui
npm test
```

## 📚 Documentation

- **[Backend Integration Guide](BACKEND_INTEGRATION_GUIDE.md)** - Complete integration instructions
- **[Implementation Summary](IMPLEMENTATION_SUMMARY.md)** - Architecture and design decisions
- **[Implementation Checklist](IMPLEMENTATION_CHECKLIST.md)** - Verification checklist
- **[Backend README](backend/README.md)** - Backend-specific documentation

## 🐛 Troubleshooting

### Backend won't start
- Check PostgreSQL is running
- Verify database exists: `cloudloadtest`
- Check port 8080 is available

### Frontend can't connect
- Verify backend is running
- Check CORS configuration
- Clear browser cache

### Authentication fails
- Clear localStorage
- Check credentials
- Verify JWT secret is set

## 🚀 Production Deployment

1. **Set strong JWT secret**
2. **Use production database**
3. **Enable HTTPS/SSL**
4. **Configure CORS for production domain**
5. **Change default passwords**
6. **Set up monitoring and logging**
7. **Configure firewall rules**
8. **Set up database backups**

See [Backend Integration Guide](BACKEND_INTEGRATION_GUIDE.md) for detailed deployment instructions.

## 🤝 Contributing

This is an academic project. Contributions are welcome for educational purposes.

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## 📄 License

MIT License - Educational/Academic Use

## 🙏 Acknowledgments

- Spring Boot Framework
- React Community
- CloudSim Project
- JMeter (inspiration)

## 📞 Support

For issues or questions:
- Check documentation in `/docs`
- Review troubleshooting guide
- Test with default users first

---

**Built with ❤️ for cloud engineering and load testing**

**Status**: ✅ Production Ready  
**Last Updated**: January 2026  
**Version**: 1.0.0
