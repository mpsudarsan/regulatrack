@echo off
title RegulaTrack - Frontend (React + Vite)
cd /d "%~dp0frontend"
echo ========================================================
echo   Starting RegulaTrack React Frontend on Port 5173
echo ========================================================
call npm run dev
pause
