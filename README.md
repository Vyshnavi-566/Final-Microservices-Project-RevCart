# RevTickets Microservices Project

## Database Configuration
- **Username:** root
- **Password:** Vyshu@566
- **Database:** revtickets

## Services and Ports
- **User Service:** http://localhost:8081
- **Event Service:** http://localhost:8082  
- **Booking Service:** http://localhost:8083
- **Payment Service:** http://localhost:8084

## Admin Credentials
- **Email:** admin@revtickets.com
- **Password:** password

## Quick Start

### 1. Start All Services
```bash
start-all-services.bat
```

### 2. Check Service Status
```bash
check-services.bat
```

### 3. Manual Service Start
```bash
# User Service
cd microservices-backend\user-service
mvn spring-boot:run

# Event Service  
cd microservices-backend\event-service
mvn spring-boot:run

# Booking Service
cd microservices-backend\booking-service
mvn spring-boot:run

# Payment Service
cd microservices-backend\payment-service
mvn spring-boot:run
```

## API Endpoints

### User Service (8081)
- POST /auth/login - User login
- POST /auth/signup - User registration
- GET /api/users - Get all users (admin)

### Event Service (8082)
- GET /api/events - Get all events
- POST /api/admin/events - Create event (admin)
- GET /api/venues - Get all venues
- POST /api/admin/venues - Create venue (admin)
- GET /api/shows - Get all shows
- POST /api/shows - Create show

### Booking Service (8083)
- GET /api/bookings - Get user bookings
- POST /api/bookings - Create booking
- GET /api/seats/{showId} - Get seats for show

### Payment Service (8084)
- POST /api/payments - Process payment
- GET /api/payments/{bookingId} - Get payment details

## Database Schema
All services use the shared `revtickets` database with tables:
- users, venues, events, shows, seats, bookings, payments

## Troubleshooting
1. Ensure MySQL is running
2. Check database credentials
3. Verify ports are not in use
4. Check service logs for errors