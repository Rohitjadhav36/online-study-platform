
# User Service - Database Design

**Project:** Online Study Platform  
**Service:** User Service  
**Database:** MySQL  
**Version:** 1.0  
**Status:** Development

---

# 1. Database Responsibility

The User Service owns and manages user account and profile data.

Other services must not directly access the User Service database.

Example:

User Service
     |
     |
User Database

Course Service
     |
     |
Course Database

Each microservice owns its own data.

---

# 2. Database Name

Development database:

online_study_user_db

---

# 3. Tables

Version 1 contains:

- users

Additional tables will be introduced when new requirements are defined.

---

# 4. Users Table

Table name:

users

## Columns

| Column | Data Type | Nullable | Constraint | Description |
|---|---|---|---|---|
| id | BIGINT | No | PK | Unique user ID |
| first_name | VARCHAR(50) | No | | User first name |
| last_name | VARCHAR(50) | No | | User last name |
| email | VARCHAR(255) | No | UNIQUE | User email |
| phone_number | VARCHAR(20) | Yes | | User phone |
| profile_image_url | VARCHAR(500) | Yes | | Profile image |
| role | VARCHAR(20) | No | | User role |
| status | VARCHAR(30) | No | | Account status |
| created_at | TIMESTAMP | No | | Creation timestamp |
| updated_at | TIMESTAMP | No | | Last update timestamp |
| last_login_at | TIMESTAMP | Yes | | Last login timestamp |

---

# 5. Primary Key

The primary key is:

id

Type:

BIGINT

The ID will be generated automatically by the application/database.

---

# 6. Email Constraint

The email column must be unique.

Constraint:

UNIQUE(email)

This prevents multiple users from registering with the same email address.

Example:

User 1:

rohit@example.com

User 2:

rohit@example.com

The second registration must be rejected.

---

# 7. Role

The role column stores:

- STUDENT
- TEACHER
- ADMIN

The role will be stored as a string.

Example:

STUDENT

The system must not store enum ordinal values such as:

0
1
2

because changing enum order could corrupt the meaning of existing database records.

---

# 8. User Status

The status column stores:

- ACTIVE
- INACTIVE
- SUSPENDED
- PENDING_VERIFICATION

The status will also be stored as a string.

---

# 9. Timestamps

The following fields are required:

created_at
updated_at

Example:

created_at = 2026-08-13 10:00:00

updated_at = 2026-08-13 12:00:00

The application should automatically maintain these values.

---

# 10. Entity Relationship

Version 1 contains only one table:

users

Therefore, there are currently no foreign-key relationships.

Future tables may introduce relationships.

---

# 11. Initial SQL Schema

Conceptual SQL:

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    profile_image_url VARCHAR(500),
    role VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    last_login_at TIMESTAMP NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
);

---

# 12. Sample Data

Example user:

INSERT INTO users (
    first_name,
    last_name,
    email,
    phone_number,
    role,
    status,
    created_at,
    updated_at
)
VALUES (
    'Rohit',
    'Jadhav',
    'rohit@example.com',
    '9876543210',
    'STUDENT',
    'ACTIVE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

---

# 13. Indexes

Version 1 requires:

- Primary key index on id
- Unique index on email

Additional indexes should be introduced only when required by actual query patterns.

Potential future indexes:

- role
- status
- created_at

---

# 14. Database Ownership Rule

The User Service is the only service that should directly access the users table.

Other services must NOT execute queries against the User Service database.

For example:

Correct:

Course Service
    |
    | API request
User Service
    |
    |
User Database

Incorrect:

Course Service
    |
    |
User Database

This preserves microservice database ownership.

---

# 15. Data Exposure

The database entity must not be returned directly through REST APIs.

Database entity:

User

API response:

UserResponse

DTO mapping must be used between the persistence layer and API layer.

---

# 16. Future Database Changes

Possible future tables:

- user_preferences
- user_addresses
- user_verification
- user_audit_logs

These should only be added when corresponding requirements are defined.

---

# 17. Migration Strategy

For Version 1 development, JPA/Hibernate schema generation may be used.

For a production-ready implementation, database migration tooling such as Flyway or Liquibase should be introduced.

Future migrations should be version-controlled.

Example:

V1__create_users_table.sql

V2__add_user_preferences.sql

V3__add_user_verification.sql