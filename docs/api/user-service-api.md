# User Service - API Specification

**Project:** Online Study Platform  
**Service:** User Service  
**API Version:** v1  
**Base Path:** /api/v1/users  
**Status:** Development

---

## 1. API Overview

The User Service provides REST APIs for managing users and their profiles.

External clients should normally access the User Service through the API Gateway.

Architecture:

Client
|
|
API Gateway
|
|
User Service

---

## 2. Base URL

Through API Gateway:

http://localhost:8080/api/v1/users

Direct User Service access during development:

http://localhost:<user-service-port>/api/v1/users

---

## 3. API Endpoints


| Method | Endpoint | Description |
|---|---|---|
| POST | /api/v1/users | Create user |
| GET | /api/v1/users/{id} | Get user by ID |
| GET | /api/v1/users?email={email} | Get user by email |
| GET | /api/v1/users | List users |
| PUT | /api/v1/users/{id} | Update user profile |
| PATCH | /api/v1/users/{id}/status | Change user status |

---

# 4. Create User

## Endpoint

POST /api/v1/users

## Description

Creates a new user.

## Request

```json
{
  "firstName": "Rohit",
  "lastName": "Jadhav",
  "email": "rohit@example.com",
  "phoneNumber": "9876543210",
  "role": "STUDENT"
}