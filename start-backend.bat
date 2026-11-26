@echo off
title RegulaTrack - Backend (Spring Boot 3 + Java 17)
cd /d "%~dp0backend"
echo ========================================================
echo   Starting RegulaTrack Spring Boot Backend on Port 8080
echo ========================================================
call .\mvnw.cmd spring-boot:run
pause
