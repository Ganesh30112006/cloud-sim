@echo off
cd /d "%~dp0backend"
echo ========================================
echo   BACKEND SERVER - Cloud Load Test
echo ========================================
echo.
echo Port: 8081
echo Login: admin / admin123
echo.
echo IMPORTANT: Keep this window open!
echo DO NOT close this window while using the app.
echo ========================================
echo.
"C:\Users\chowd\Downloads\apache-maven-3.9.11\bin\mvn.cmd" spring-boot:run
