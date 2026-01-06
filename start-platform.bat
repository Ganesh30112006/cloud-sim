@echo off
echo ============================================
echo Cloud Load Testing Platform - Quick Start
echo ============================================
echo.

REM Check if PostgreSQL is running
echo [1/4] Checking PostgreSQL...
pg_isready -h localhost -p 5432 >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: PostgreSQL is not running!
    echo Please start PostgreSQL service first.
    echo.
    pause
    exit /b 1
)
echo PostgreSQL is running ✓
echo.

REM Start Backend
echo [2/4] Starting Backend (Spring Boot)...
start "Backend Server" cmd /k "cd backend && mvnw.cmd spring-boot:run"
echo Backend starting on http://localhost:8080
echo.

REM Wait a bit for backend to start
echo [3/4] Waiting for backend to initialize (30 seconds)...
timeout /t 30 /nobreak >nul

REM Start Frontend
echo [4/4] Starting Frontend (React)...
start "Frontend Server" cmd /k "cd cloud-simulator-ui && npm run dev"
echo Frontend starting on http://localhost:5173
echo.

echo ============================================
echo ✅ Platform Started Successfully!
echo ============================================
echo.
echo Backend API:  http://localhost:8080/api
echo Frontend UI:  http://localhost:5173
echo.
echo Press any key to open the browser...
pause >nul

start http://localhost:5173

echo.
echo To stop the servers, close the terminal windows.
echo.
pause
