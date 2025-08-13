@echo off
echo ========================================
echo Starting Document Comparison Application
echo ========================================
echo.

echo Starting services in separate windows...
echo.

echo [1/3] Starting Python Flask Service...
start "Python Flask Service" cmd /k "cd backend\python-scripts && python flask_service.py"
timeout /t 3 /nobreak >nul

echo [2/3] Starting Spring Boot Backend...
start "Spring Boot Backend" cmd /k "cd backend && mvn spring-boot:run"
timeout /t 5 /nobreak >nul

echo [3/3] Starting Angular Frontend...
start "Angular Frontend" cmd /k "cd frontend\document-comparison-frontend && npm start"

echo.
echo ========================================
echo Services Starting...
echo ========================================
echo Python Flask Service: http://localhost:5000
echo Spring Boot Backend:   http://localhost:8080
echo Angular Frontend:      http://localhost:4200
echo ========================================
echo.
echo Wait for all services to start, then open:
echo http://localhost:4200
echo.
echo Press any key to exit...
pause >nul
