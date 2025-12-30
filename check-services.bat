@echo off
echo Checking RevTickets Microservices Status...
echo.

echo Checking User Service (Port 8081)...
curl -s http://localhost:8081/actuator/health || echo User Service is DOWN

echo.
echo Checking Event Service (Port 8082)...
curl -s http://localhost:8082/actuator/health || echo Event Service is DOWN

echo.
echo Checking Booking Service (Port 8083)...
curl -s http://localhost:8083/actuator/health || echo Booking Service is DOWN

echo.
echo Checking Payment Service (Port 8084)...
curl -s http://localhost:8084/actuator/health || echo Payment Service is DOWN

echo.
pause