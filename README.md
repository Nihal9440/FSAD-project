# FoodShare Backend - Spring Boot

A modern food donation platform backend built with Spring Boot, Spring Data JPA, JWT Authentication, and MySQL.

## Prerequisites

- Java 21 LTS
- Maven 3.8+
- MySQL 8.0+

## Setup Instructions

### 1. Clone and Navigate
```bash
cd food-share-backend-springboot
```

### 2. Install Dependencies
Maven automatically downloads dependencies when you build the project.

### 3. Database Setup

Create the MySQL database:
```bash
mysql -u root -p

CREATE DATABASE foodshare;
USE foodshare;

# Run schema file location or copy the SQL:
```

The database tables will be created automatically by Hibernate (JPA) when you start the application with `ddl-auto=update` in `application.properties`.

### 4. Configure Environment

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/foodshare?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password

# JWT
jwt.secret=change_this_to_a_strong_secret_key_in_production
jwt.expiration=604800000  # 7 days in milliseconds

# CORS
cors.allowed-origins=http://localhost:5173
```

### 5. Build and Run

**Development Mode (with auto-reload):**
```bash
mvn clean install
mvn spring-boot:run
```

**Production Build:**
```bash
mvn clean package
java -jar target/food-share-backend-1.0.0.jar
```

The server will start at `http://localhost:5000`

## Project Structure

```
src/main/java/com/foodshare/
├── FoodShareApplication.java          # Main Spring Boot application
├── controller/                        # REST Controllers
│   ├── AuthController.java
│   ├── FoodController.java
│   ├── RequestController.java
│   └── UserController.java
├── service/                           # Business Logic Services
│   ├── AuthService.java
│   ├── FoodPostService.java
│   ├── RequestService.java
│   ├── UserService.java
│   └── JwtProvider.java
├── entity/                            # JPA Entities
│   ├── User.java
│   ├── FoodPost.java
│   └── Request.java
├── repository/                        # Spring Data JPA Repositories
│   ├── UserRepository.java
│   ├── FoodPostRepository.java
│   └── RequestRepository.java
├── dto/                               # Data Transfer Objects
│   ├── AuthRequest.java
│   ├── RegisterRequest.java
│   ├── AuthResponse.java
│   ├── UserDTO.java
│   ├── FoodPostDTO.java
│   ├── RequestDTO.java
│   ├── CreateFoodPostRequest.java
│   └── CreateRequestRequest.java
└── security/                          # Security Configuration
    ├── SecurityConfig.java
    └── JwtFilter.java
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `GET /api/auth/verify` - Verify JWT token
- `GET /api/auth/health` - Health check

### Food Posts
- `GET /api/food` - Get all food posts (with filters)
- `GET /api/food/{id}` - Get food post details
- `POST /api/food` - Create food post (requires DONOR role)
- `PATCH /api/food/{id}/status` - Update food post status
- `DELETE /api/food/{id}` - Delete food post

### Requests
- `GET /api/requests` - Get requests (with filters)
- `POST /api/requests` - Create request (requires NGO role)
- `PATCH /api/requests/{id}/status` - Update request status

### Users
- `GET /api/users` - Get all users (ADMIN only)
- `GET /api/users/profile/{id}` - Get user profile
- `PUT /api/users/profile` - Update user profile
- `PATCH /api/users/{userId}/block` - Block user (ADMIN only)
- `PATCH /api/users/{userId}/unblock` - Unblock user (ADMIN only)

## Authentication

Include JWT token in Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

## Testing

### Using cURL
```bash
# Register
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "phone": "9876543210",
    "role": "donor",
    "password": "password123",
    "confirmPassword": "password123"
  }'

# Login
curl -X POST http://localhost:5000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

### Using Postman
Import the endpoints and set the Authorization header with the token received from login.

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Connection refused | Check MySQL is running on port 3306 |
| Table doesn't exist | Ensure `spring.jpa.hibernate.ddl-auto=update` is set |
| Port 5000 already in use | Change `server.port` in `application.properties` |
| JWT validation fails | Verify `jwt.secret` is strong and consistent |
| CORS errors | Check `cors.allowed-origins` matches your frontend URL |

## Performance Tips

1. **Database Indexes**: Already configured on foreign keys and frequently searched columns
2. **JSON Web Tokens**: Uses HMAC-SHA256 for signing
3. **Connection Pooling**: HikariCP configured with 10 connections
4. **Lazy Loading**: Configured on JPA relationships

## Security Features

- JWT-based authentication
- Password hashing with BCrypt
- CORS configuration
- Request validation with Jakarta Bean Validation
- Role-based access control (@PreAuthorize)
- CSRF protection disabled for API usage

## License

MIT License

## Support

For issues or questions, contact the development team.
