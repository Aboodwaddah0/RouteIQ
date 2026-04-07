# Shipment Tracking System

A real-time shipment tracking application built with Spring Boot, WebSocket, and MySQL.

## Features

- 🔐 **Authentication & Authorization** - JWT-based security with role-based access control
- 📦 **Shipment Management** - Create, track, and manage shipments with unique tracking IDs
- 🔄 **Real-time Updates** - WebSocket integration for live shipment status notifications
- 👥 **User Management** - Complete CRUD operations for user accounts
- 📊 **Status History** - Track complete lifecycle of shipment status changes
- 🚨 **Global Exception Handling** - Standardized error responses across the application
- 🐳 **Docker Support** - Containerized deployment with Docker Compose

## Tech Stack

- **Java 21**
- **Spring Boot 4.0.5**
- **Spring Security** with JWT
- **Spring Data JPA**
- **WebSocket** (STOMP)
- **MySQL 8.0**
- **Lombok**
- **Maven**
- **Docker & Docker Compose**

## Prerequisites

- Java 21 or higher
- Maven 3.9+
- MySQL 8.0+ (if running locally)
- Docker & Docker Compose (for containerized deployment)

## Getting Started

### Option 1: Run with Docker (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd shipment
   ```

2. **Start the application with Docker Compose**
   ```bash
   docker-compose up -d
   ```

3. **Check logs**
   ```bash
   docker-compose logs -f app
   ```

4. **Access the application**
   - API: http://localhost:8080
   - WebSocket: ws://localhost:8080/ws

5. **Stop the application**
   ```bash
   docker-compose down
   ```

### Option 2: Run Locally

1. **Configure MySQL Database**
   
   Create a database named `shipment`:
   ```sql
   CREATE DATABASE shipment;
   ```

2. **Update database credentials**
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/shipment
   spring.datasource.username=root
   spring.datasource.password=1234
   ```

3. **Build and run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123",
  "email": "john@example.com",
  "city": "New York",
  "address": "123 Main St",
  "phoneNumber": "+1234567890",
  "role": "USER"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "message": "Login successful"
}
```

### Shipment Endpoints

#### Create Shipment
```http
POST /api/v1/shipments
Authorization: Bearer <token>
Content-Type: application/json

{
  "origin": "New York",
  "destination": "Los Angeles",
  "estimatedDelivery": "2026-04-15T10:00:00"
}
```

#### Get All Shipments
```http
GET /api/v1/shipments
Authorization: Bearer <token>
```

#### Get Shipment by ID
```http
GET /api/v1/shipments/{id}
Authorization: Bearer <token>
```

#### Get Shipment by Tracking ID
```http
GET /api/v1/shipments/tracking/{trackingId}
Authorization: Bearer <token>
```

#### Update Shipment Status
```http
PUT /api/v1/shipments/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "IN_TRANSIT",
  "currentLocation": "Chicago",
  "message": "Package arrived at sorting facility",
  "changedBy": "admin",
  "reasonCode": "NORMAL_TRANSIT"
}
```

#### Get Shipment History
```http
GET /api/v1/shipments/{id}/history
Authorization: Bearer <token>
```

### User Management Endpoints

#### Get All Users
```http
GET /api/v1/users
Authorization: Bearer <token>
```

#### Get User by ID
```http
GET /api/v1/users/{id}
Authorization: Bearer <token>
```

#### Create User
```http
POST /api/v1/users
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "jane_doe",
  "password": "password123",
  "email": "jane@example.com",
  "city": "Boston",
  "address": "456 Oak Ave",
  "phoneNumber": "+1987654321",
  "zipCode": "02101",
  "role": "ADMIN"
}
```

#### Update User
```http
PUT /api/v1/users/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "jane_doe_updated",
  "password": "newpassword123",
  "email": "jane.new@example.com",
  "city": "Boston",
  "address": "789 Pine St",
  "phoneNumber": "+1987654321",
  "zipCode": "02102",
  "role": "ADMIN"
}
```

#### Delete User
```http
DELETE /api/v1/users/{id}
Authorization: Bearer <token>
```

## WebSocket Integration

### Connect to WebSocket
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to all shipment updates
    stompClient.subscribe('/topic/shipment-status-updates', function(message) {
        console.log('Update:', JSON.parse(message.body));
    });
    
    // Subscribe to specific shipment
    stompClient.subscribe('/topic/shipment/123', function(message) {
        console.log('Shipment 123 Update:', JSON.parse(message.body));
    });
});
```

## Exception Handling

The application includes a global exception handler that returns standardized error responses:

```json
{
  "timestamp": "2026-04-07T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Shipment not found with id: 123",
  "path": "/api/v1/shipments/123"
}
```

**Exception Types:**
- `ResourceNotFoundException` - 404 Not Found
- `InvalidCredentialsException` - 401 Unauthorized
- `DuplicateResourceException` - 409 Conflict
- `FileStorageException` - 500 Internal Server Error
- `FileNotFoundException` - 404 Not Found
- `IllegalArgumentException` - 400 Bad Request
- `MethodArgumentNotValidException` - 400 Bad Request

## Project Structure

```
shipment/
├── src/
│   └── main/
│       └── java/com/example/shipment/shipment/
│           ├── config/          # Configuration classes
│           │   ├── CorsConfig.java
│           │   ├── SecurityConfig.java
│           │   └── WebSocketConfig.java
│           ├── controller/      # REST controllers
│           │   ├── AuthController.java
│           │   ├── ShipmentController.java
│           │   └── UserController.java
│           ├── dto/             # Data Transfer Objects
│           │   ├── AuthDto.java
│           │   ├── ErrorResponse.java
│           │   ├── ShipmentDto.java
│           │   └── UserDto.java
│           ├── entity/          # JPA entities
│           │   ├── CustomUserDetails.java
│           │   ├── Role.java
│           │   ├── Shipment.java
│           │   ├── ShipmentStatus.java
│           │   ├── ShipmentStatusHistory.java
│           │   └── User.java
│           ├── exception/       # Custom exceptions
│           │   ├── DuplicateResourceException.java
│           │   ├── FileNotFoundException.java
│           │   ├── FileStorageException.java
│           │   ├── GlobalExceptionHandler.java
│           │   ├── InvalidCredentialsException.java
│           │   └── ResourceNotFoundException.java
│           ├── repository/      # JPA repositories
│           │   ├── ShipmentRepository.java
│           │   ├── ShipmentStatusHistoryRepository.java
│           │   └── UserRepository.java
│           ├── security/        # Security components
│           │   └── JwtAuthFilter.java
│           └── service/         # Business logic
│               ├── AuthService.java
│               ├── CustomUserDetailsService.java
│               ├── JwtService.java
│               ├── ShipmentService.java
│               └── UserService.java
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
└── pom.xml
```

## Database Schema

### Users Table
- `id` - Primary key
- `username` - Unique username
- `password` - Encrypted password
- `email` - User email
- `city` - User city
- `address` - User address
- `phone_number` - Contact number
- `zip_code` - Postal code
- `role` - USER/ADMIN

### Shipments Table
- `id` - Primary key
- `tracking_id` - Unique tracking identifier
- `origin` - Shipment origin location
- `destination` - Delivery destination
- `status` - Current shipment status
- `current_location` - Current location
- `estimated_delivery` - Estimated delivery date
- `created_at` - Creation timestamp
- `updated_at` - Last update timestamp

### Shipment Status History Table
- `id` - Primary key
- `shipment_id` - Foreign key to Shipment
- `status` - Status at that time
- `event_type` - Type of event (CREATED, STATUS_UPDATED)
- `location` - Location when event occurred
- `message` - Event message
- `changed_by` - User who made the change
- `reason_code` - Reason for status change
- `timestamp` - When event occurred

## Docker Commands

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Rebuild images
docker-compose build --no-cache

# Build only the app image
docker build -t shipment-app .

# Run app container with custom env variables
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/shipment \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=1234 \
  shipment-app
```

## Security

- JWT token-based authentication
- Password encryption using BCrypt
- Role-based access control (USER, ADMIN)
- CORS configuration for cross-origin requests
- Non-root user in Docker container

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License.

## Contact

For questions or support, please open an issue in the repository.
