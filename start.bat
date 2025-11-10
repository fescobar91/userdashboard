@echo off
REM ====================================
REM   User Dashboard - Quick Start
REM ====================================

echo.
echo ====================================
echo   User Dashboard - Quick Start
echo ====================================
echo.

REM Check if Docker is running
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not running. Please start Docker Desktop.
    pause
    exit /b 1
)

echo [1/4] Starting Docker services (PostgreSQL, Kafka, Zookeeper)...
cd backend
docker-compose up -d

echo.
echo [2/4] Waiting for services to be ready (15 seconds)...
timeout /t 15 /nobreak >nul

echo.
echo [3/4] Starting Backend (Spring Boot)...
start cmd /k "cd /d %cd% && echo [BACKEND] Starting Spring Boot... && mvn spring-boot:run"

echo.
echo [4/4] Starting Frontend (Angular)...
cd ..\frontend
start cmd /k "cd /d %cd% && echo [FRONTEND] Starting Angular... && npm start"

echo.
echo ====================================
echo   Services Starting...
echo ====================================
echo.
echo Backend:  http://localhost:8080
echo Swagger:  http://localhost:8080/swagger-ui/index.html
echo Frontend: http://localhost:4200
echo.
echo Default Admin Login:
echo   Email:    admin@test.com
echo   Password: admin123
echo.
echo Press any key to exit this window (services will continue running)...
pause >nul
