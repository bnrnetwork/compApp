@echo off
echo ========================================
echo Document Comparison Application Setup
echo ========================================
echo.

echo [1/4] Setting up Python environment...
cd backend\python-scripts
pip install -r requirements.txt
if %errorlevel% neq 0 (
    echo ERROR: Failed to install Python dependencies
    pause
    exit /b 1
)
cd ..\..

echo.
echo [2/4] Installing Angular dependencies...
cd frontend\document-comparison-frontend
call npm install
if %errorlevel% neq 0 (
    echo ERROR: Failed to install Angular dependencies
    pause
    exit /b 1
)
cd ..\..

echo.
echo [3/4] Building Spring Boot application...
cd backend
call mvn clean compile
if %errorlevel% neq 0 (
    echo ERROR: Failed to build Spring Boot application
    pause
    exit /b 1
)
cd ..

echo.
echo [4/4] Setup completed successfully!
echo.
echo ========================================
echo Next Steps:
echo ========================================
echo 1. Start Python Flask service (optional):
echo    cd backend\python-scripts
echo    python flask_service.py
echo.
echo 2. Start Spring Boot backend:
echo    cd backend
echo    mvn spring-boot:run
echo.
echo 3. Start Angular frontend:
echo    cd frontend\document-comparison-frontend
echo    npm start
echo.
echo 4. Open browser: http://localhost:4200
echo ========================================
echo.
pause
