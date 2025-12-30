@echo off
echo ========================================
echo Running TestNG Tests for All Services
echo ========================================

cd microservices-backend

echo.
echo [1/3] Running Booking Service Tests...
cd booking-service
call mvn test -Dtest=**/*Test
if %ERRORLEVEL% NEQ 0 (
    echo FAILED: Booking Service Tests
) else (
    echo PASSED: Booking Service Tests
)
cd ..

echo.
echo [2/3] Running User Service Tests...
cd user-service
call mvn test -Dtest=**/*Test
if %ERRORLEVEL% NEQ 0 (
    echo FAILED: User Service Tests
) else (
    echo PASSED: User Service Tests
)
cd ..

echo.
echo [3/3] Running Event Service Tests...
cd event-service
call mvn test -Dtest=**/*Test
if %ERRORLEVEL% NEQ 0 (
    echo FAILED: Event Service Tests
) else (
    echo PASSED: Event Service Tests
)
cd ..

echo.
echo ========================================
echo All Tests Completed
echo ========================================
pause