# Design Decisions and Technical Approach

## Overview
This document outlines the key design decisions, architectural choices, and assumptions made during the development of the Task Management API.

## Architectural Decisions

### 1. Layered Architecture
**Decision**: Implemented a three-tier architecture (Controller → Service → Repository)

**Rationale**:
- Clear separation of concerns
- Easy to test each layer independently
- Maintainable and scalable structure
- Industry standard pattern

**Trade-offs**:
- More files and classes
- Slight overhead for simple operations
- Benefits outweigh costs for production systems

### 2. RESTful API Design
**Decision**: Followed REST principles with resource-based URLs

**Endpoints Design**:
```
GET    /api/tasks              # Collection resource
POST   /api/tasks              # Create in collection
GET    /api/tasks/{id}         # Single resource
PUT    /api/tasks/{id}         # Full update
DELETE /api/tasks/{id}         # Remove resource
PATCH  /api/tasks/{id}/complete # Partial update
```

**Rationale**:
- Standard HTTP methods for operations
- Predictable URL structure
- PATCH for partial updates (complete action)
- Clear resource hierarchy

### 3. In-Memory Data Storage
**Decision**: Used ConcurrentHashMap for thread-safe in-memory storage

**Implementation**:
```java
private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
private final AtomicLong idCounter = new AtomicLong(1);
```

**Rationale**:
- No database setup required
- Thread-safe operations
- Fast read/write performance
- Suitable for demo/prototype

**Limitations**:
- Data lost on restart
- No persistence
- Not suitable for production
- Limited scalability

**Future Enhancement**: Easy migration to JPA/Hibernate

### 4. JWT Authentication
**Decision**: Implemented JWT-based stateless authentication

**Rationale**:
- Stateless authentication (no server-side sessions)
- Scalable across multiple instances
- Industry standard for REST APIs
- Self-contained tokens

**Implementation Details**:
- HS256 algorithm for signing
- 24-hour token expiration
- Tokens include username claim
- Secure secret key configuration

**Security Considerations**:
- Secret key should be externalized
- HTTPS required in production
- Token refresh not implemented (future enhancement)

### 5. Exception Handling Strategy
**Decision**: Global exception handler with custom exceptions

**Approach**:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(TaskNotFoundException.class)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ExceptionHandler(Exception.class)
}
```

**Benefits**:
- Centralized error handling
- Consistent error responses
- Clean controller code
- Easy to maintain

**Error Response Format**:
```json
{
  "status": 404,
  "message": "Task not found with id: 123",
  "timestamp": "2025-10-24T10:00:00",
  "errors": []
}
```

### 6. Validation Strategy
**Decision**: Bean Validation (JSR-380) with custom annotations

**Implementation**:
```java
@NotBlank(message = "Title is required")
private String title;

@NotNull(message = "Due date is required")
private LocalDate dueDate;
```

**Benefits**:
- Declarative validation
- Automatic error messages
- Reusable across layers
- Standard Java specification

### 7. DTO Pattern
**Decision**: Separate DTOs for requests and responses

**Structure**:
- `TaskRequest`: For create/update operations
- `TaskResponse`: For API responses
- `Task`: Internal domain model

**Rationale**:
- Decouples API contract from domain model
- Prevents over-posting vulnerabilities
- Flexible API evolution
- Clear separation of concerns

**Trade-off**: More classes, but better maintainability

### 8. Status Enum Design
**Decision**: Enum for task status with three states

```java
public enum TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED
}
```

**Rationale**:
- Type-safe status values
- Easy to extend
- Clear semantics
- JSON serialization support

**Alternative Considered**: String constants (rejected due to type safety)

## Code Quality Decisions

### 1. Lombok Usage
**Decision**: Use Lombok to reduce boilerplate

**Annotations Used**:
- `@Data`: Getters, setters, toString, equals, hashCode
- `@Builder`: Fluent object creation
- `@RequiredArgsConstructor`: Constructor injection
- `@Slf4j`: Logging

**Benefits**:
- Less code to maintain
- Focus on business logic
- Consistent implementation

**Caution**: Team must understand Lombok

### 2. Logging Strategy
**Decision**: SLF4J with strategic log levels

**Approach**:
```java
log.debug("Fetching task with id: {}", id);
log.info("Task created successfully with id: {}", id);
log.error("Error occurred", exception);
```

**Levels Used**:
- DEBUG: Detailed flow information
- INFO: Important business events
- ERROR: Exception situations

### 3. HTTP Status Codes
**Decision**: Proper REST status codes for all scenarios

**Mapping**:
- `200 OK`: Successful GET, PUT, PATCH
- `201 Created`: Successful POST
- `204 No Content`: Successful DELETE
- `400 Bad Request`: Validation errors
- `401 Unauthorized`: Authentication failure
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Unexpected errors

## Testing Decisions

### 1. Testing Strategy
**Decision**: Unit tests for service layer, integration tests for controllers

**Coverage**:
- Service layer: Business logic testing
- Controller layer: HTTP endpoint testing
- Mock external dependencies

**Tools**:
- JUnit 5: Test framework
- Mockito: Mocking framework
- Spring Test: Controller testing

### 2. Test Structure
**Pattern**: Arrange-Act-Assert (AAA)

```java
@Test
void createTask_ShouldReturnCreatedTask() {
    // Arrange
    when(repository.save(any())).thenReturn(task);
    
    // Act
    TaskResponse result = service.createTask(request);
    
    // Assert
    assertNotNull(result);
    verify(repository, times(1)).save(any());
}
```

## Configuration Decisions

### 1. Application Properties
**Decision**: Externalized configuration

**Key Properties**:
```properties
server.port=8080
jwt.secret=<secure-key>
jwt.expiration=86400000
logging.level.com.example=DEBUG
```

**Benefits**:
- Environment-specific configuration
- No code changes for config
- Security best practice

### 2. Security Configuration
**Decision**: Permit authentication endpoints, secure everything else

```java
.requestMatchers("/api/auth/**").permitAll()
.anyRequest().authenticated()
```

**Rationale**:
- Login must be accessible
- All other endpoints require authentication
- Stateless session management

## Assumptions

1. **Single Tenant**: No multi-tenancy support
2. **UTC Timezone**: All timestamps in UTC
3. **No Soft Delete**: Hard delete implementation
4. **Simple Authentication**: Username/password only
5. **No Rate Limiting**: Not implemented
6. **No Caching**: Direct repository access
7. **No Pagination**: All tasks returned at once
8. **English Only**: No internationalization

## Trade-offs and Limitations

### Current Limitations
1. No database persistence
2. No user registration
3. No task ownership
4. No file attachments
5. No email notifications
6. No audit trail
7. No API versioning
8. No comprehensive documentation (Swagger)

### Production Readiness Roadmap
1. Add database integration
2. Implement user management
3. Add comprehensive logging and monitoring
4. Implement rate limiting
5. Add API documentation (Swagger/OpenAPI)
6. Implement caching strategy
7. Add pagination and filtering
8. Implement audit logging
9. Add health check endpoints
10. Configure HTTPS and security headers

## Performance Considerations

### Current Implementation
- O(1) lookup by ID (HashMap)
- O(n) for listing all tasks
- Thread-safe operations (ConcurrentHashMap)
- No caching implemented

### Optimization Opportunities
1. Implement caching for frequently accessed tasks
2. Add pagination to reduce payload size
3. Implement lazy loading for task descriptions
4. Add database indexing (when migrated)

## Security Considerations

### Implemented
- JWT authentication
- Password encryption (BCrypt)
- Input validation
- CSRF protection disabled (stateless API)
- SQL injection prevention (no SQL)

### Future Enhancements
- Rate limiting per user
- API key authentication option
- OAuth2 integration
- Role-based access control (RBAC)
- IP whitelisting
- Request signing
- Token refresh mechanism

## Scalability Considerations

### Current State
- Single instance deployment
- In-memory storage (not scalable)
- Stateless authentication (scalable)

### Future Improvements
- Database connection pooling
- Horizontal scaling capability
- Load balancer ready
- Distributed caching (Redis)
- Message queue integration
- Microservices architecture

## Conclusion

The Task Management API demonstrates clean architecture, proper REST principles, and production-ready code patterns. While using in-memory storage for simplicity, the design allows easy migration to persistent storage. The implementation focuses on code quality, testability, and maintainability while providing a solid foundation for future enhancements.
