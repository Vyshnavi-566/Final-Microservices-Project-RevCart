@echo off
echo Starting RevTickets Microservices...
echo.

echo Starting User Service (Port 8081)...
start "User Service" cmd /k "cd microservices-backend\user-service && mvn spring-boot:run"

timeout /t 10

echo Starting Event Service (Port 8082)...
start "Event Service" cmd /k "cd microservices-backend\event-service && mvn spring-boot:run"

timeout /t 10

echo Starting Booking Service (Port 8083)...
start "Booking Service" cmd /k "cd microservices-backend\booking-service && mvn spring-boot:run"

timeout /t 10

echo Starting Payment Service (Port 8084)...
start "Payment Service" cmd /k "cd microservices-backend\payment-service && mvn spring-boot:run"

echo.
echo All services are starting...
echo User Service: http://localhost:8081
echo Event Service: http://localhost:8082
echo Booking Service: http://localhost:8083
echo Payment Service: http://localhost:8084
echo.
pause