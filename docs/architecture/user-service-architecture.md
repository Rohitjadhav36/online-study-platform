# User Service - Architecture

**Project:** Online Study Platform  
**Service:** User Service  
**Version:** 1.0  
**Status:** Development

---

# 1. Overview

The User Service is an independent microservice responsible for managing user accounts and user profile information.

The service follows a layered architecture and communicates with other services through well-defined APIs.

The User Service owns its own database and does not allow other microservices to directly access its database.

---

# 2. Position in the System

The User Service is part of the following microservices architecture:


                         Client
                           |
                           ↓
                    +-------------+
                    | API Gateway |
                    +------+------+
                           |
                           ↓
                    +-------------+
                    | User Service|
                    +------+------+
                           |
                           ↓
                    +-------------+
                    |    MySQL    |
                    | User DB     |
                    +-------------+
---

# 3. Internal Layered Architecture

The User Service follows a layered architecture:

                    REST Request
                         |
                         ↓
                +----------------+
                |   Controller   |
                +-------+--------+
                        |
                        ↓
                +----------------+
                |    Service     |
                | Business Logic |
                +-------+--------+
                        |
                        ↓
                +----------------+
                |   Repository   |
                +-------+--------+
                        |
                        ↓
                +----------------+
                | JPA / Hibernate|
                +-------+--------+
                        |
                        ↓
                +----------------+
                |     MySQL      |
                +----------------+
### Controller Layer

Responsible for:

- Receiving HTTP requests
- Request validation
- Calling the service layer
- Returning HTTP responses

The Controller should not contain business logic.

### Service Layer

Responsible for:

- Business logic
- Business validation
- Coordinating repositories
- User creation and update
- User retrieval
- User status management

### Repository Layer

Responsible for:

- Database communication
- CRUD operations
- User queries

### Entity Layer

Represents the database structure.

Main entity:

`User`

### DTO Layer

DTOs define the API contract and prevent database entities from being directly exposed through REST APIs.

Initial DTOs include:

- `CreateUserRequest`
- `UpdateUserRequest`
- `ChangeUserStatusRequest`
- `UserResponse`
## 4. Service Responsibilities

The User Service is responsible for:

- User registration
- User profile management
- User retrieval
- User updates
- User roles
- User account status
- User validation
- User-related business rules

The User Service is not responsible for:

- Courses
- Course enrollment
- Learning progress
- Assignments
- Live classes
- Chat
- Notifications
- Payments

These responsibilities belong to other services.

## 5. Configuration and Service Discovery

### Config Server

The User Service obtains centralized configuration from Config Server.

```text
User Service
     |
     ↓
Config Server
     |
     ↓
GitHub Configuration Repository
```
Configuration file:
user-service.yml

Eureka

The User Service registers itself with Eureka:

User Service
     |
     | Registration
     ↓
Eureka Server

Service name:

user-service

Other services can discover the User Service through Eureka instead of using hardcoded service addresses.

That's clearer.

---

# 6. Section 6 needs one important correction

You currently have:

```text
Client
  |
  ↓
API Gateway
  |
  ↓
Eureka
  |
  ↓
User Service

```

The API Gateway is responsible for routing requests, while the User Service handles user-related business logic.

# 7. Database Ownership

The User Service owns its own database.
```text
User Service
     |
     ↓
User Database
```

Other services must not directly access the User Service database.

Correct:
```text
Course Service
      |
      | API Request
      ↓
User Service
      |
      ↓
User Database
```
Incorrect:
```text
Course Service
      |
      ↓
User Database
```
This follows the database-per-service principle.

---
# 8. Package Structure

The initial package structure will be:
```text
com.onlinestudy.userservice
│
├── controller
│   └── UserController
│
├── service
│   ├── UserService
│   └── UserServiceImpl
│
├── repository
│   └── UserRepository
│
├── entity
│   └── User
│
├── dto
│   ├── CreateUserRequest
│   ├── UpdateUserRequest
│   ├── ChangeUserStatusRequest
│   └── UserResponse
│
├── mapper
│   └── UserMapper
│
├── enums
│   ├── Role
│   └── UserStatus
│
├── exception
│   ├── UserNotFoundException
│   ├── DuplicateEmailException
│   ├── InvalidRoleException
│   ├── InvalidUserStatusException
│   └── GlobalExceptionHandler
│
└── UserServiceApplication
```
--- 
# 9. Request Processing Flow

Example: creating a user.
```text
Client
  |
  | POST /api/v1/users
  ↓
API Gateway
  |
  ↓
UserController
  |
  ↓
CreateUserRequest
  |
  ↓
UserService
  |
  ↓
UserMapper
  |
  ↓
UserRepository
  |
  ↓
MySQL
  |
  ↓
User Entity
  |
  ↓
UserResponse
  |
  ↓
Client
```
The controller handles HTTP communication, the service handles business logic, and the repository handles database operations.