@echo off
title Cloud Simulator Backend - Port 8081
echo ================================================
echo   Cloud Simulator Backend Server
echo ================================================
echo.
echo Port: 8081
echo Login: admin / admin123
echo.
echo DO NOT CLOSE THIS WINDOW
echo.
cd /d "%~dp0"
"C:\Users\chowd\Downloads\apache-maven-3.9.11\bin\mvn.cmd" spring-boot:run
pause
