@echo off
title RegulaTrack Platform Launcher
echo ==============================================================================
echo   RegulaTrack - Financial Transaction Monitoring & Compliance Platform
echo ==============================================================================
echo.
echo Launching Spring Boot Backend in a separate window...
start "RegulaTrack Backend" cmd /c "%~dp0start-backend.bat"

echo Waiting 5 seconds for backend initialization...
timeout /t 5 >nul

echo Launching React Frontend in a separate window...
start "RegulaTrack Frontend" cmd /c "%~dp0start-frontend.bat"

echo.
echo ==============================================================================
echo   Services Launched!
echo   - Frontend: http://localhost:5173
echo   - Backend API: http://localhost:8080/api
echo   - Swagger API Docs: http://localhost:8080/swagger-ui.html
echo   - In-Memory H2 Console: http://localhost:8080/h2-console
echo ==============================================================================
echo.
pause
