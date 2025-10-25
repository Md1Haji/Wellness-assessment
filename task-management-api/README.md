# Task Management API

A RESTful API for managing tasks built with Spring Boot, featuring JWT authentication, comprehensive error handling, and in-memory storage.

## Table of Contents
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Authentication](#authentication)
- [Testing](#testing)
- [Design Decisions](#design-decisions)
- [Project Structure](#project-structure)

## Features

- ✅ Full CRUD operations for tasks
- ✅ JWT-based authentication
- ✅ Input validation
- ✅ Comprehensive error handling
- ✅ RESTful API design
- ✅ In-memory data storage
- ✅ Unit tests with JUnit 5 and Mockito
- ✅ Logging with SLF4J
- ✅ API documentation

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
  - Spring Web
  - Spring Security
  - Spring Validation
- **JWT (JSON Web Tokens)** - io.jsonwebtoken:jjwt
- **Lombok** - Reduce boilerplate code
- **JUnit 5** - Unit testing
- **Mockito** - Mocking framework
- **Maven** - Dependency management

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)

## Installation

1. Clone the repository:
```bash
git clone <your-repository-url>
cd task-management-api
```

2. Build the project:
```bash
mvn clean install
```

## Running the Application

1. Start the application:
```bash
mvn spring-boot:run
```

2. The application will start on `http://localhost:8080`

3. You should see logs indicating successful startup:
```
Started TaskManagementApplication in X.XXX seconds
```

## API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin"
}
```

**Demo Users:**
- Username: `admin`, Password: `admin123`
- Username: `user`, Password: `user123`

### Task Endpoints

All task endpoints require authentication. Include the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

#### Get All Tasks
```http
GET /api/tasks
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "Complete project documentation",
    "description": "Write comprehensive README",
    "dueDate": "2025-10-31",
    "status": "IN_PROGRESS",
    "createdAt": "2025-10-24T10:00:00",
    "updatedAt": "2025-10-24T10:00:00"
  }
]
```

#### Get Task by ID
```http
GET /api/tasks/{id}
```

**Response:** Same as individual task object above

#### Create Task
```http
POST /api/tasks
Content-Type: application/json

{
  "title": "New Task",
  "description": "Task description",
  "dueDate": "2025-10-31",
  "status": "PENDING"
}
```

**Status Values:** `PENDING`, `IN_PROGRESS`, `COMPLETED`

**Response:** Returns created task with status `201 Created`

#### Update Task
```http
PUT /api/tasks/{id}
Content-Type: application/json

{
  "title": "Updated Task",
  "description": "Updated description",
  "dueDate": "2025-11-15",
  "status": "IN_PROGRESS"
}
```

**Response:** Returns updated task with status `200 OK`

#### Delete Task
```http
DELETE /api/tasks/{id}
```

**Response:** Status `204 No Content`

#### Mark Task as Complete
```http
PATCH /api/tasks/{id}/complete
```

**Response:** Returns updated task with status set to `COMPLETED`

### Error Responses

#### Validation Error (400)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2025-10-24T10:00:00",
  "errors": [
    "title: Title is required",
    "dueDate: Due date is required"
  ]
}
```

#### Not Found (404)
```json
{
  "status": 404,
  "message": "Task not found with id: 123",
  "timestamp": "2025-10-24T10:00:00"
}
```

#### Unauthorized (401)
```json
{
  "status": 401,
  "message": "Unauthorized"
}
```

## Authentication

This API uses JWT (JSON Web Token) for authentication:

1. **Login** using `/api/auth/login` to get a JWT token
2. **Include the token** in all subsequent requests:
   ```
   Authorization: Bearer <your-jwt-token>
   ```
3. **Token expiration**: Tokens expire after 24 hours (configurable in `application.properties`)

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=TaskServiceTest
```

### Test Coverage
The project includes:
- **Unit tests** for service layer (TaskServiceTest)
- **Integration tests** for controller layer (TaskControllerTest)
- Tests cover:
  - CRUD operations
  - Error scenarios
  - Validation
  - Task completion

### Example cURL Commands

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

#### Create Task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-token>" \
  -d '{
    "title": "Complete API documentation",
    "description": "Write comprehensive API docs",
    "dueDate": "2025-10-31",
    "status": "PENDING"
  }'
```

#### Get All Tasks
```bash
curl -X GET http://localhost:8080/api/tasks \
  -H "Authorization: Bearer <your-token>"
```

#### Update Task
```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-token>" \
  -d '{
    "title": "Updated task title",
    "description": "Updated description",
    "dueDate": "2025-11-15",
    "status": "IN_PROGRESS"
  }'
```

#### Mark Task as Complete
```bash
curl -X PATCH http://localhost:8080/api/tasks/1/complete \
  -H "Authorization: Bearer <your-token>"
```

#### Delete Task
```bash
curl -X DELETE http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer <your-token>"
```

## Design Decisions

### Architecture
- **Layered Architecture**: Controller → Service → Repository
- **Separation of Concerns**: Each layer has distinct responsibilities
- **DTOs**: Separate request/response objects from domain models

### Data Storage
- **In-Memory Storage**: ConcurrentHashMap for thread-safe operations
- **AtomicLong**: Thread-safe ID generation
- **No Database**: Simplifies setup and focuses on API design

### Security
- **JWT Authentication**: Stateless authentication mechanism
- **BCrypt Password Encoding**: Secure password hashing
- **Spring Security**: Industry-standard security framework

### Error Handling
- **Global Exception Handler**: Centralized error handling
- **Custom Exceptions**: Domain-specific exceptions (TaskNotFoundException)
- **Validation**: Bean Validation (JSR-380) for input validation
- **HTTP Status Codes**: Proper REST status codes for all scenarios

### Code Quality
- **Lombok**: Reduces boilerplate code
- **Builder Pattern**: Fluent object creation
- **Logging**: SLF4J for comprehensive logging
- **Constants**: Centralized configuration in application.properties

### Testing
- **Unit Tests**: Test business logic in isolation
- **Mocking**: Mockito for dependency mocking
- **Test Coverage**: Focus on critical paths and edge cases

## Project Structure

```
task-management-api/
├── src/
│   ├── main/
│   │   ├── java/com/example/taskmanagement/
│   │   │   ├── controller/         # REST controllers
│   │   │   │   ├── TaskController.java
│   │   │   │   └── AuthController.java
│   │   │   ├── service/            # Business logic
│   │   │   │   └── TaskService.java
│   │   │   ├── repository/         # Data access
│   │   │   │   └── TaskRepository.java
│   │   │   ├── model/              # Domain models
│   │   │   │   ├── Task.java
│   │   │   │   └── TaskStatus.java
│   │   │   ├── dto/                # Data transfer objects
│   │   │   │   ├── TaskRequest.java
│   │   │   │   ├── TaskResponse.java
│   │   │   │   ├── AuthRequest.java
│   │   │   │   ├── AuthResponse.java
│   │   │   │   └── ErrorResponse.java
│   │   │   ├── exception/          # Custom exceptions
│   │   │   │   ├── TaskNotFoundException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── security/           # Security components
│   │   │   │   ├── JwtUtil.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── config/             # Configuration
│   │   │   │   └── SecurityConfig.java
│   │   │   └── TaskManagementApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/taskmanagement/
│           ├── service/
│           │   └── TaskServiceTest.java
│           └── controller/
│               └── TaskControllerTest.java
├── pom.xml
└── README.md
```

## Assumptions

1. **Single User Context**: No user-specific task isolation (all users see all tasks)
2. **In-Memory Storage**: Data is lost on application restart
3. **Demo Users**: Hardcoded users for authentication demonstration
4. **No Pagination**: All tasks returned in single request
5. **Simple Authorization**: No role-based access control
6. **UTC Timestamps**: All timestamps in UTC

## Future Enhancements

- Database integration (PostgreSQL/MySQL)
- User registration and management
- Task assignment to users
- Task filtering and search
- Pagination and sorting
- Task priority levels
- Task categories/tags
- File attachments
- Email notifications
- Audit logging
- API rate limiting
- Swagger/OpenAPI documentation

## License

This project is created for demonstration purposes.

## Contact

For questions or feedback, please contact the development team.
