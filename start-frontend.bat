@echo off
cd /d "%~dp0cloud-simulator-ui"
echo ========================================
echo   FRONTEND SERVER - Cloud Load Test
echo ========================================
echo.
echo Opening browser at http://localhost:5174
echo.
echo IMPORTANT: Keep this window open!
echo DO NOT close this window while using the app.
echo ========================================
echo.
call npm run dev
