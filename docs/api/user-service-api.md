# User Service - API Specification

**Project:** Online Study Platform  
**Service:** User Service  
**API Version:** v1  
**Base Path:** `/api/v1/users`  
**Status:** Development

---

## 1. API Overview

The User Service provides REST APIs for managing user accounts and user profile information.

The service is responsible for:

- Creating users
- Retrieving users
- Searching users by email
- Retrieving students with pagination
- Updating user profiles
- Managing user account status

External clients should normally access the User Service through the API Gateway.

```text
Client
   |
   v
API Gateway
   |
   v
User Service
```

During development, the User Service APIs may also be accessed directly.

---

## 2. Base URL

### Through API Gateway

```text
http://localhost:8080/api/v1/users
```

### Direct User Service Access

```text
http://localhost:<user-service-port>/api/v1/users
```

---

## 3. API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/users` | Create a new user |
| GET | `/api/v1/users/{id}` | Get user by ID |
| GET | `/api/v1/users/search?email={email}` | Get user by email |
| GET | `/api/v1/users/students?page=0&size=20` | Get students with pagination |
| PUT | `/api/v1/users/{id}` | Update user profile |
| PATCH | `/api/v1/users/{id}/status` | Change user account status |

Hard delete is not supported in User Service V1.

User deactivation is handled through the user status.

---

## 4. Create User

### Endpoint

```http
POST /api/v1/users
```

### Description

Creates a new user account.

### Request Body

```json
{
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT"
}
```

### Request Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `firstName` | String | Yes | User's first name |
| `lastName` | String | Yes | User's last name |
| `email` | String | Yes | Unique email address |
| `phoneNumber` | String | No | User's phone number |
| `role` | Enum | Yes | User role |

### Supported Roles

```text
STUDENT
TEACHER
ADMIN
```

### Server-Managed Fields

The following fields must not be provided by the client during registration:

```text
id
status
createdAt
updatedAt
lastLoginAt
```

The database generates the user ID.

The User Service manages the user status and timestamps.

The `lastLoginAt` field is managed by the authentication/login workflow.

Profile image is not part of user registration in V1.

### Successful Response

**HTTP Status: `201 CREATED`**

```json
{
  "id": 1,
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT",
  "status": "ACTIVE",
  "createdAt": "2026-08-14T10:30:00",
  "updatedAt": "2026-08-14T10:30:00",
  "lastLoginAt": null
}
```

### Possible Errors

#### Duplicate Email

**HTTP Status: `409 CONFLICT`**

```text
Email already exists
```

#### Validation Failure

**HTTP Status: `400 BAD REQUEST`**

Possible causes:

- First name is blank
- Last name is blank
- Email is blank
- Email format is invalid
- Field exceeds the allowed length
- Required field is missing

---

## 5. Get User by ID

### Endpoint

```http
GET /api/v1/users/{id}
```

### Description

Retrieves a user by their unique ID.

### Example Request

```http
GET /api/v1/users/1
```

### Successful Response

**HTTP Status: `200 OK`**

```json
{
  "id": 1,
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT",
  "status": "ACTIVE",
  "createdAt": "2026-08-14T10:30:00",
  "updatedAt": "2026-08-14T10:30:00",
  "lastLoginAt": null
}
```

### User Not Found

**HTTP Status: `404 NOT FOUND`**

```text
User not found with id: 999
```

---

## 6. Get User by Email

### Endpoint

```http
GET /api/v1/users/search?email={email}
```

### Description

Retrieves a user using their unique email address.

### Example Request

```http
GET /api/v1/users/search?email=rohit@example.com
```

### Successful Response

**HTTP Status: `200 OK`**

```json
{
  "id": 1,
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT",
  "status": "ACTIVE",
  "createdAt": "2026-08-14T10:30:00",
  "updatedAt": "2026-08-14T10:30:00",
  "lastLoginAt": null
}
```

### User Not Found

**HTTP Status: `404 NOT FOUND`**

```text
User not found with email: unknown@example.com
```

---

## 7. Get Students with Pagination

### Endpoint

```http
GET /api/v1/users/students
```

### Description

Retrieves users whose role is `STUDENT`.

The endpoint uses pagination to avoid returning a large number of users in a single response.

### Query Parameters

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `page` | Integer | No | `0` | Page number |
| `size` | Integer | No | `20` | Number of records per page |

### Example Request

```http
GET /api/v1/users/students?page=0&size=20
```

### Successful Response

**HTTP Status: `200 OK`**

```json
{
  "content": [
    {
      "id": 1,
      "firstName": "Rohit",
      "lastName": "Jadhav",
      "email": "rohit@example.com",
      "phoneNumber": "9876543210",
      "role": "STUDENT",
      "status": "ACTIVE",
      "createdAt": "2026-08-14T10:30:00",
      "updatedAt": "2026-08-14T10:30:00",
      "lastLoginAt": null
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

Only users with the following role are returned:

```text
STUDENT
```

---

## 8. Update User Profile

### Endpoint

```http
PUT /api/v1/users/{id}
```

### Description

Updates the editable profile information of an existing user.

The request represents the complete editable user profile.

### Example Request

```http
PUT /api/v1/users/1
```

### Request Body

```json
{
  "firstName": "Rohit Kumar",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9999999999"
}
```

### Request Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `firstName` | String | Yes | Updated first name |
| `lastName` | String | Yes | Updated last name |
| `email` | String | Yes | Updated unique email |
| `phoneNumber` | String | No | Updated phone number |

### Fields Not Updated by This API

The following fields cannot be modified through the normal profile update API:

```text
id
role
status
createdAt
updatedAt
lastLoginAt
```

Role and status are managed separately.

### Successful Response

**HTTP Status: `200 OK`**

```json
{
  "id": 1,
  "firstName": "Rohit Kumar",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9999999999",
  "role": "STUDENT",
  "status": "ACTIVE",
  "createdAt": "2026-08-14T10:30:00",
  "updatedAt": "2026-08-14T11:00:00",
  "lastLoginAt": null
}
```

### User Not Found

**HTTP Status: `404 NOT FOUND`**

```text
User not found with id: 1
```

### Duplicate Email

**HTTP Status: `409 CONFLICT`**

A duplicate email error is returned when the requested email already belongs to another user.

If the email belongs to the same user being updated, the update is allowed.

---

## 9. Change User Status

### Endpoint

```http
PATCH /api/v1/users/{id}/status
```

### Description

Updates only the account status of an existing user.

This endpoint is used for:

- Activating a user
- Deactivating a user
- Suspending a user
- Marking a user as pending verification

### Example Request

```http
PATCH /api/v1/users/1/status
```

### Request Body

```json
{
  "status": "SUSPENDED"
}
```

### Supported Status Values

```text
ACTIVE
INACTIVE
PENDING_VERIFICATION
SUSPENDED
```

### Successful Response

**HTTP Status: `200 OK`**

```json
{
  "id": 1,
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT",
  "status": "SUSPENDED",
  "createdAt": "2026-08-14T10:30:00",
  "updatedAt": "2026-08-14T11:30:00",
  "lastLoginAt": null
}
```

### User Not Found

**HTTP Status: `404 NOT FOUND`**

```text
User not found with id: 1
```

---

## 10. User Response

The standard `UserResponse` contains the following fields:

```json
{
  "id": 1,
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT",
  "status": "ACTIVE",
  "createdAt": "2026-08-14T10:30:00",
  "updatedAt": "2026-08-14T10:30:00",
  "lastLoginAt": null
}
```

### Response Fields

| Field | Type | Description |
|-------|------|-------------|
| `id` | Long | Unique user identifier |
| `firstName` | String | User's first name |
| `lastName` | String | User's last name |
| `email` | String | User's email address |
| `phoneNumber` | String | User's phone number |
| `role` | Enum | User role |
| `status` | Enum | User account status |
| `createdAt` | DateTime | User creation timestamp |
| `updatedAt` | DateTime | Last update timestamp |
| `lastLoginAt` | DateTime | Last successful login timestamp |

Profile image information is not included in V1.

Profile image functionality may be added later as part of user profile management.

---

## 11. Validation Rules

Validation is performed on request DTOs at the API boundary.

### First Name

```text
Required
Minimum length: 2
Maximum length: 50
```

### Last Name

```text
Required
Minimum length: 2
Maximum length: 50
```

### Email

```text
Required
Valid email format
Maximum length: 255
Must be unique
```

### Phone Number

```text
Optional
Maximum length: 20
```

### Role

Supported values:

```text
STUDENT
TEACHER
ADMIN
```

### Status

Supported values:

```text
ACTIVE
INACTIVE
PENDING_VERIFICATION
SUSPENDED
```

---

## 12. Server-Managed Fields

The following fields are managed by the User Service and should not normally be supplied by clients:

```text
id
status
createdAt
updatedAt
lastLoginAt
```

### ID

The user ID is generated by the database.

### Status

The initial status is controlled by the User Service.

Status changes are performed through the dedicated status API.

### Created At

The `createdAt` field records when the user was created.

It is generated by the server.

### Updated At

The `updatedAt` field records the last modification time.

It is managed by the server.

### Last Login At

The `lastLoginAt` field records the user's most recent successful login.

It is managed by the authentication/login workflow.

---

## 13. Error Handling

The User Service uses appropriate HTTP status codes for API errors.

| Status Code | Meaning | Usage |
|-------------|---------|-------|
| `200 OK` | Request successful | GET, PUT, PATCH |
| `201 CREATED` | Resource created | POST |
| `400 BAD REQUEST` | Invalid request | Validation failure |
| `404 NOT FOUND` | Resource not found | User does not exist |
| `409 CONFLICT` | Resource conflict | Duplicate email |
| `500 INTERNAL SERVER ERROR` | Internal server error | Unexpected server error |

---

## 14. API Design Rules

The User Service follows these rules:

1. User entities are not directly exposed through REST APIs.
2. Request DTOs are used for incoming API data.
3. Response DTOs are used for outgoing API data.
4. Request validation is performed on DTOs.
5. Business validation is performed in the service layer.
6. The User Service owns its database.
7. Other services must not directly access the User Service database.
8. Email addresses must be unique.
9. User IDs are generated by the database.
10. User status is changed through a dedicated PATCH endpoint.
11. Role is not modified through the normal profile update API.
12. Server-managed fields cannot be modified through normal client requests.
13. Student filtering is performed at the database level.
14. Student listing uses pagination.
15. Hard deletion is not supported in User Service V1.
16. User deactivation is handled through user status.
17. External clients should normally access the User Service through the API Gateway.

---

## 15. API Processing Flow

### Create User

```text
Client
   |
   v
POST /api/v1/users
   |
   v
API Gateway
   |
   v
UserController
   |
   v
CreateUserRequest
   |
   v
Validation
   |
   v
UserService
   |
   v
UserMapper
   |
   v
UserRepository
   |
   v
MySQL
   |
   v
User
   |
   v
UserMapper
   |
   v
UserResponse
   |
   v
Client
```

### Get User

```text
Client
   |
   v
GET /api/v1/users/{id}
   |
   v
API Gateway
   |
   v
UserController
   |
   v
UserService
   |
   v
UserRepository
   |
   v
MySQL
   |
   v
User
   |
   v
UserMapper
   |
   v
UserResponse
   |
   v
Client
```

### Get User by Email

```text
Client
   |
   v
GET /api/v1/users/search?email={email}
   |
   v
API Gateway
   |
   v
UserController
   |
   v
UserService
   |
   v
UserRepository
   |
   v
MySQL
   |
   v
User
   |
   v
UserMapper
   |
   v
UserResponse
   |
   v
Client
```

### Get Students

```text
Client
   |
   v
GET /api/v1/users/students?page=0&size=20
   |
   v
API Gateway
   |
   v
UserController
   |
   v
Pageable
   |
   v
UserService
   |
   v
UserRepository
   |
   v
MySQL
   |
   | WHERE role = 'STUDENT'
   | Pagination
   v
Page<User>
   |
   v
UserMapper
   |
   v
Page<UserResponse>
   |
   v
Client
```

### Update User Profile

```text
Client
   |
   v
PUT /api/v1/users/{id}
   |
   v
UserController
   |
   v
UpdateUserRequest
   |
   v
Validation
   |
   v
UserService
   |
   v
Find existing User
   |
   +---- User not found
   |          |
   |          v
   |   UserNotFoundException
   |
   v
Check email uniqueness
   |
   v
Update allowed fields
   |
   v
UserRepository
   |
   v
MySQL
   |
   v
Updated User
   |
   v
UserMapper
   |
   v
UserResponse
   |
   v
Client
```

### Change User Status

```text
Client
   |
   v
PATCH /api/v1/users/{id}/status
   |
   v
UserController
   |
   v
ChangeUserStatusRequest
   |
   v
Validation
   |
   v
UserService
   |
   v
Find existing User
   |
   +---- User not found
   |          |
   |          v
   |   UserNotFoundException
   |
   v
Update status
   |
   v
UserRepository
   |
   v
MySQL
   |
   v
Updated User
   |
   v
UserMapper
   |
   v
UserResponse
   |
   v
Client
```

---

## 16. Current V1 API Summary

```text
POST   /api/v1/users
       -> Create user

GET    /api/v1/users/{id}
       -> Get user by ID

GET    /api/v1/users/search?email={email}
       -> Get user by email

GET    /api/v1/users/students?page=0&size=20
       -> Get students with pagination

PUT    /api/v1/users/{id}
       -> Update user profile

PATCH  /api/v1/users/{id}/status
       -> Activate, deactivate, suspend, or change verification status
```

The User Service V1 does not provide a hard-delete API.

Profile image functionality is planned for a later version and is not part of user registration in V1.
