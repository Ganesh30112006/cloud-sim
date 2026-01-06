# 🚀 DEPLOYMENT & SETUP GUIDE

## Prerequisites

### Required Software
- **Java**: Version 17 or higher
- **Node.js**: Version 18 or higher
- **PostgreSQL**: Version 14 or higher
- **Maven**: Version 3.8 or higher (or use Maven wrapper)
- **Git**: For version control

### System Requirements
- **RAM**: Minimum 4 GB (8 GB recommended)
- **CPU**: 2+ cores
- **Disk**: 2 GB free space

---

## 📦 Step-by-Step Setup

### 1. Database Configuration

#### Install PostgreSQL
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install postgresql postgresql-contrib

# macOS (Homebrew)
brew install postgresql@14
brew services start postgresql@14

# Windows
# Download from https://www.postgresql.org/download/windows/
```

#### Create Database
```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create database
CREATE DATABASE cloudloadtest;

-- Create user (if needed)
CREATE USER clouduser WITH PASSWORD 'your_secure_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE cloudloadtest TO clouduser;

-- Exit
\q
```

---

### 2. Backend Setup

#### Navigate to Backend Directory
```bash
cd backend
```

#### Configure Application Properties
Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudloadtest
    username: postgres  # or clouduser
    password: postgres  # Change this!
    
jwt:
  secret: ${JWT_SECRET:YOUR_SUPER_SECRET_KEY_CHANGE_THIS_IN_PRODUCTION}
  expiration: 86400000  # 24 hours
```

**⚠️ IMPORTANT**: 
- Change the JWT secret in production
- Use environment variables for sensitive data

#### Build the Application
```bash
# Using Maven wrapper (recommended)
./mvnw clean install

# Or using installed Maven
mvn clean install
```

#### Run the Backend
```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or using installed Maven
mvn spring-boot:run

# Or run the JAR directly
java -jar target/loadtest-backend-1.0.0.jar
```

**Backend will start on**: `http://localhost:8080`

#### Verify Backend
```bash
curl http://localhost:8080/api/health
```

Expected response:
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

### 3. Frontend Setup

#### Navigate to Frontend Directory
```bash
cd cloud-simulator-ui
```

#### Install Dependencies
```bash
npm install
```

#### Configure Environment
Create `.env` file:
```bash
VITE_API_URL=http://localhost:8080/api
```

For production:
```bash
VITE_API_URL=https://your-production-api.com/api
```

#### Run Development Server
```bash
npm run dev
```

**Frontend will start on**: `http://localhost:5173`

#### Build for Production
```bash
npm run build
```

Output will be in `dist/` directory.

---

### 4. Initialize Roles (First Run)

The application will auto-create roles on first user registration, or you can manually insert them:

```sql
INSERT INTO roles (name, description) VALUES 
  ('ADMIN', 'Full system access including user management'),
  ('TESTER', 'Can run tests and view own results'),
  ('VIEWER', 'Read-only access to own results');
```

---

### 5. Create First Admin User

#### Via API (Recommended)
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@example.com",
    "password": "Admin@123",
    "role": "ADMIN"
  }'
```

#### Via UI
1. Open `http://localhost:5173`
2. Click "Register"
3. Fill in details
4. Role will default to TESTER
5. Manually update role in database if needed

---

## 🔧 Configuration Options

### Backend Configuration (`application.yml`)

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudloadtest
    username: postgres
    password: postgres
    
  jpa:
    hibernate:
      ddl-auto: update  # Use 'validate' in production
    show-sql: false     # Set to false in production
    
jwt:
  secret: ${JWT_SECRET:change-this-secret-key}
  expiration: 86400000  # 24 hours

loadtest:
  max-rps: 1000              # Maximum allowed RPS
  max-duration: 3600         # Maximum test duration (seconds)
  thread-pool-size: 100      # Thread pool for load testing
  request-timeout: 30000     # HTTP request timeout (ms)
  allowed-domains:
    - localhost
    - 127.0.0.1
    - example.com

logging:
  level:
    com.cloudsim.loadtest: INFO
    org.springframework.security: WARN
```

### Frontend Configuration (`.env`)

```bash
# API Base URL
VITE_API_URL=http://localhost:8080/api

# App Configuration
VITE_APP_NAME=Cloud Load Testing Platform
VITE_APP_VERSION=1.0.0

# Feature Flags
VITE_ENABLE_REAL_TIME_MODE=true
VITE_MAX_RPS=1000
```

---

## 🐳 Docker Deployment

### Create `Dockerfile` for Backend
```dockerfile
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Create `Dockerfile` for Frontend
```dockerfile
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Docker Compose
Create `docker-compose.yml`:
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:14-alpine
    environment:
      POSTGRES_DB: cloudloadtest
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/cloudloadtest
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
      JWT_SECRET: your-production-secret-key
    depends_on:
      - postgres

  frontend:
    build: ./cloud-simulator-ui
    ports:
      - "80:80"
    environment:
      VITE_API_URL: http://localhost:8080/api
    depends_on:
      - backend

volumes:
  postgres_data:
```

### Run with Docker Compose
```bash
docker-compose up -d
```

---

## 🔒 Production Security Checklist

### Backend
- [ ] Change JWT secret to a strong random key
- [ ] Use environment variables for sensitive data
- [ ] Set `ddl-auto: validate` (not `update`)
- [ ] Disable SQL logging (`show-sql: false`)
- [ ] Use HTTPS for API endpoints
- [ ] Configure CORS properly
- [ ] Enable rate limiting
- [ ] Set up monitoring and logging
- [ ] Use strong database passwords
- [ ] Restrict database access

### Frontend
- [ ] Set production API URL
- [ ] Enable HTTPS
- [ ] Configure CSP headers
- [ ] Minify and optimize assets
- [ ] Enable gzip compression
- [ ] Set up CDN (optional)
- [ ] Configure proper CORS

### Database
- [ ] Use strong passwords
- [ ] Enable SSL connections
- [ ] Regular backups
- [ ] Limit network access
- [ ] Monitor query performance

---

## 📊 Monitoring

### Application Logs
```bash
# Backend logs
tail -f logs/application.log

# Or with Docker
docker logs -f backend
```

### Database Monitoring
```sql
-- Active connections
SELECT * FROM pg_stat_activity;

-- Database size
SELECT pg_database_size('cloudloadtest');

-- Table sizes
SELECT schemaname, tablename, pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

---

## 🧪 Testing the Deployment

### 1. Health Check
```bash
curl http://localhost:8080/api/health
```

### 2. Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123",
    "role": "TESTER"
  }'
```

### 3. Run Test
```bash
# Get token from registration response
TOKEN="your-jwt-token-here"

curl -X POST http://localhost:8080/api/tests/run \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "mode": "SIMULATION",
    "testType": "LOAD",
    "requestsPerSecond": 10,
    "durationSeconds": 30,
    "vmCpuCores": 4,
    "vmMemoryMB": 4096
  }'
```

### 4. Check Results
```bash
curl http://localhost:8080/api/tests/my \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🔧 Troubleshooting

### Backend Issues

#### "Cannot connect to database"
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Check connection
psql -U postgres -d cloudloadtest

# Verify application.yml settings
```

#### "Port 8080 already in use"
```bash
# Find process using port
lsof -i :8080  # macOS/Linux
netstat -ano | findstr :8080  # Windows

# Kill process or change port in application.yml
```

#### "JWT validation failed"
- Check token expiration
- Verify JWT secret matches
- Ensure token format is `Bearer <token>`

### Frontend Issues

#### "API calls failing"
- Verify VITE_API_URL in `.env`
- Check CORS configuration in backend
- Inspect browser console for errors

#### "Build fails"
```bash
# Clear node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

### Database Issues

#### "Migration errors"
```bash
# Reset database (CAUTION: deletes all data)
DROP DATABASE cloudloadtest;
CREATE DATABASE cloudloadtest;

# Then restart backend to recreate tables
```

---

## 📈 Performance Optimization

### Backend
- Increase thread pool size for high loads
- Configure JVM heap size: `-Xmx4g -Xms2g`
- Enable database connection pooling
- Add Redis cache for frequent queries

### Frontend
- Enable gzip compression
- Use CDN for static assets
- Implement lazy loading
- Optimize bundle size

### Database
- Add indexes on frequently queried columns
- Configure appropriate `shared_buffers`
- Regular VACUUM operations
- Monitor slow queries

---

## 🆘 Support

For deployment issues:
1. Check application logs
2. Review this deployment guide
3. Verify all prerequisites are met
4. Check firewall/security group settings
5. Open a GitHub issue with detailed error logs

---

**Deployment Guide Version**: 1.0
**Last Updated**: January 5, 2026
