# User Service - Requirements

**Project:** Online Study Platform  
**Service:** User Service  
**Version:** 1.0  
**Status:** Development

---

## 1. Purpose

The User Service is responsible for managing user accounts and user profile information within the Online Study Platform.

The service owns user-related data and provides APIs for creating, retrieving, updating, and managing user accounts.

---

## 2. Responsibilities

The User Service is responsible for:

- User registration
- User profile management
- User retrieval
- User retrieval by email
- User listing
- User profile update
- User account status management
- User role management
- Request validation
- Duplicate email detection
- Exception handling
- Pagination
- User account auditing information
- Health monitoring
- Service registration with Eureka
- Centralized configuration through Config Server

---

## 3. Out of Scope

The User Service will NOT manage:

- Courses
- Course enrollment
- Learning progress
- Assignments
- Live classes
- Chat
- Notifications
- Payments
- Video storage
- Course ratings

These responsibilities belong to other services.

---

## 4. User Roles

The initial system supports:

- STUDENT
- TEACHER
- ADMIN

### STUDENT

A student can manage and view their own profile.

### TEACHER

A teacher can manage and view their own profile.

Course creation and course management will be handled by the Course Service.

### ADMIN

An administrator can:

- View users
- Search users
- Manage user status
- Manage users where authorized
- Manage roles where authorized

---

## 5. User Account Status

The system supports:

- ACTIVE
- INACTIVE
- SUSPENDED
- PENDING_VERIFICATION

### ACTIVE

The account is active and can be used normally.

### INACTIVE

The account has been deactivated.

### SUSPENDED

The account has been temporarily blocked.

### PENDING_VERIFICATION

The account has been created but requires verification.

---

## 6. User Information

A user contains:

| Field | Required | Description |
|---|---|---|
| id | Yes | Unique user identifier |
| firstName | Yes | User first name |
| lastName | Yes | User last name |
| email | Yes | Unique email address |
| phoneNumber | No | User phone number |
| profileImageUrl | No | Profile image URL |
| role | Yes | User role |
| status | Yes | Account status |
| createdAt | Yes | Creation timestamp |
| updatedAt | Yes | Last update timestamp |
| lastLoginAt | No | Last successful login |

---

## 7. Registration Requirements

The system must:

1. Validate the registration request.
2. Validate the email format.
3. Check whether the email already exists.
4. Validate the requested role.
5. Create the user.
6. Set the initial account status.
7. Set creation and update timestamps.
8. Save the user.
9. Return the created user.

Duplicate email addresses must not be allowed.

---

## 8. Profile Update Requirements

Users can update:

- firstName
- lastName
- phoneNumber
- profileImageUrl

The following fields cannot be changed through the normal profile update API:

- id
- email
- role
- status
- createdAt

Role and status changes require dedicated operations.

---

## 9. Validation Requirements

### firstName

- Required
- Minimum length: 2
- Maximum length: 50

### lastName

- Required
- Minimum length: 2
- Maximum length: 50

### email

- Required
- Valid email format
- Unique
- Maximum length: 255

### phoneNumber

- Optional
- Must have a valid format when provided

### role

Must be one of:

- STUDENT
- TEACHER
- ADMIN

---

## 10. Error Handling

The service must implement centralized exception handling.

Expected exceptions:

- UserNotFoundException
- DuplicateEmailException
- InvalidUserStatusException
- InvalidRoleException

The service should return a consistent error response.

---

## 11. Pagination

The user listing API must support pagination.

Example:

GET /api/v1/users?page=0&size=20

The service should not return all users in a single response.

---

## 12. Service Discovery

The User Service must register itself with Eureka.

Expected service name:

user-service

The service must appear as UP in the Eureka dashboard when running correctly.

---

## 13. Centralized Configuration

The User Service must obtain configuration from Config Server.

Configuration flow:

User Service
|
|
Config Server
|
|
GitHub Configuration Repository

Expected configuration file:

user-service.yml

---

## 14. Health Monitoring

Spring Boot Actuator must be enabled.

Required endpoint:

GET /actuator/health

Expected response:

{
"status": "UP"
}

---

## 15. Security

Authentication and authorization will be implemented in a later phase.

The final system should support:

- Authentication
- Role-based authorization
- Protected user APIs
- Admin-only operations
- User ownership checks

Passwords, tokens, and other sensitive information must never be exposed through APIs or logs.

---

## 16. Testing Requirements

The service should contain:

### Unit Tests

- User creation
- User retrieval
- User update
- Duplicate email
- User not found
- Status change

### Controller Tests

- Request validation
- HTTP status codes
- Response structure
- Error responses

### Integration Tests

- Database operations
- Repository operations
- API-to-database flow

---

## 17. Future Enhancements

The following features are deferred:

- OAuth2 / OpenID Connect
- Keycloak/Auth0 integration
- JWT authentication
- Email verification
- Password reset
- Kafka user events
- Redis caching
- Distributed tracing
- Audit events
- Profile image storage
- Advanced user search

These will be introduced in later phases.

---

## 18. Definition of Done

The User Service Version 1 is complete when:

- [ ] Project setup completed
- [ ] Config Server integration completed
- [ ] Eureka registration completed
- [ ] MySQL connection completed
- [ ] User entity implemented
- [ ] Role enum implemented
- [ ] UserStatus enum implemented
- [ ] Repository implemented
- [ ] DTOs implemented
- [ ] Mapper implemented
- [ ] Service layer implemented
- [ ] Controller implemented
- [ ] Validation implemented
- [ ] Exception handling implemented
- [ ] Pagination implemented
- [ ] Actuator health verified
- [ ] Unit tests implemented
- [ ] Controller tests implemented
- [ ] Integration tests implemented
- [ ] API tested
- [ ] API Gateway routing verified
- [ ] Eureka registration verified
- [ ] Documentation updated
- [ ] Pull Request created
- [ ] Code reviewed
- [ ] Feature merged into main