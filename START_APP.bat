@echo off
echo.
echo ========================================
echo   Cloud Load Testing Platform
echo ========================================
echo.
echo Starting both Backend and Frontend...
echo.
echo Two windows will open:
echo   1. Backend Server (Port 8081)
echo   2. Frontend Server (Port 5174)
echo.
echo IMPORTANT:
echo - Keep BOTH windows open while using the app
echo - Wait 30 seconds for backend to fully start
echo - Browser will auto-open to http://localhost:5174
echo - Login: admin / admin123
echo.
echo ========================================
echo.
pause

start "Backend Server" cmd /k "%~dp0start-backend.bat"
timeout /t 5 /nobreak >nul
start "Frontend Server" cmd /k "%~dp0start-frontend.bat"

echo.
echo Both servers are starting...
echo Wait 30 seconds, then the browser will open automatically.
echo.
timeout /t 30 /nobreak
start http://localhost:5174
echo.
echo Done! Check the server windows for any errors.
pause
