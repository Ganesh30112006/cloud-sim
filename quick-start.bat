@echo off
REM Quick Start Script for Cloud Load Testing Platform (Windows)

echo ============================================================
echo   Cloud Load Testing Platform - Quick Start
echo ============================================================
echo.

REM Check Java
echo [92mChecking prerequisites...[0m
echo.
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [91mError: Java not found. Please install Java 17 or higher.[0m
    pause
    exit /b 1
)
echo [92m[OK] Java found[0m

REM Check Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [91mError: Maven not found. Please install Maven.[0m
    pause
    exit /b 1
)
echo [92m[OK] Maven found[0m

REM Check Node
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [91mError: Node.js not found. Please install Node.js.[0m
    pause
    exit /b 1
)
echo [92m[OK] Node.js found[0m

echo.
echo ============================================================
echo   DATABASE SETUP
echo ============================================================
echo.
echo Please ensure PostgreSQL is running and create the database:
echo.
echo   psql -U postgres
echo   CREATE DATABASE cloudloadtest;
echo   \q
echo.
pause

echo.
echo ============================================================
echo   BUILDING BACKEND
echo ============================================================
echo.
cd backend
echo Running: mvn clean install
call mvn clean install -DskipTests

if %errorlevel% neq 0 (
    echo [91mError: Backend build failed[0m
    cd ..
    pause
    exit /b 1
)
echo [92m[OK] Backend built successfully[0m

echo.
echo ============================================================
echo   INSTALLING FRONTEND DEPENDENCIES
echo ============================================================
echo.
cd ..\cloud-simulator-ui
echo Running: npm install
call npm install

if %errorlevel% neq 0 (
    echo [91mError: Frontend installation failed[0m
    cd ..
    pause
    exit /b 1
)
echo [92m[OK] Frontend dependencies installed[0m

cd ..

echo.
echo ============================================================
echo   SETUP COMPLETE!
echo ============================================================
echo.
echo To start the application:
echo.
echo 1. Start Backend (in terminal 1):
echo    cd backend
echo    mvn spring-boot:run
echo.
echo 2. Start Frontend (in terminal 2):
echo    cd cloud-simulator-ui
echo    npm run dev
echo.
echo 3. Open browser: http://localhost:5173
echo.
echo Default login credentials:
echo   Admin  - username: admin,  password: admin123
echo   Tester - username: tester, password: tester123
echo   Viewer - username: viewer, password: viewer123
echo.
echo Documentation:
echo   - BACKEND_INTEGRATION_GUIDE.md
echo   - IMPLEMENTATION_SUMMARY.md
echo   - backend\README.md
echo.
echo Happy Testing!
echo.
pause
