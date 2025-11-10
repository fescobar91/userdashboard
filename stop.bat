@echo off
REM ====================================
REM   User Dashboard - Stop All Services
REM ====================================

echo.
echo ====================================
echo   Stopping All Services...
echo ====================================
echo.

echo [1/2] Stopping Docker services...
cd backend
docker-compose down

echo.
echo [2/2] Docker services stopped.
echo.
echo Note: Close any running terminal windows manually.
echo       (Backend and Frontend terminals)
echo.
pause
