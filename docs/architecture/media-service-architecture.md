# Media Service — Architecture

**Project:** Online Study Platform  
**Service:** Media Service  
**Architecture Style:** Microservices  
**API Version:** v1  
**Status:** Development

## 1. Architectural Role

The Media Service manages media assets independently from Course Service.

Core flow:

```text
Receive file
    |
    v
Validate file
    |
    v
Store file in object storage
    |
    v
Store metadata
    |
    v
Return mediaId
```

Other services reference the media asset using `mediaId`.

## 2. High-Level Architecture

```text
                         Client
                           |
                           v
                    +-------------+
                    | API Gateway |
                    +------+------+
                           |
                           v
                    +-------------+
                    | Media       |
                    | Service     |
                    +------+------+
                           |
              +------------+------------+
              |                         |
              v                         v
       +-------------+           +---------------+
       | Media DB    |           | Object Storage|
       | Metadata    |           | MinIO / S3    |
       +-------------+           +---------------+
```

## 3. Internal Architecture

```text
Controller
    |
    v
Service
    |
    +--> Validation
    |
    +--> Storage Service
    |
    v
Repository
    |
    v
Media Database
```

Storage should be abstracted:

```text
MediaService
     |
     v
StorageService
     |
     +--> MinioStorageService
```

Later:

```text
StorageService
     |
     +--> S3StorageService
```

## 4. Suggested Package Structure

```text
com.onlinestudy.media_service
│
├── controller
│   └── MediaController
│
├── service
│   ├── MediaService
│   └── impl
│       └── MediaServiceImpl
│
├── storage
│   ├── StorageService
│   └── MinioStorageService
│
├── repository
│   └── MediaRepository
│
├── entity
│   └── Media
│
├── dto
│   ├── MediaResponse
│   ├── MediaAccessResponse
│   └── MediaStatusResponse
│
├── enums
│   ├── MediaType
│   └── MediaStatus
│
├── exception
│   ├── MediaNotFoundException
│   ├── UnsupportedMediaTypeException
│   ├── FileSizeExceededException
│   └── GlobalExceptionHandler
│
├── config
│   └── StorageConfig
│
└── MediaServiceApplication
```

## 5. Upload Flow

```text
Client
  |
  | multipart/form-data
  v
API Gateway
  |
  v
Media Controller
  |
  v
Media Service
  |
  +--> Validate file
  |
  +--> Generate UUID
  |
  +--> Generate storage key
  |
  +--> Store object
  |
  +--> Save metadata
  |
  v
MediaResponse
  |
  v
Client
```

## 6. Object Storage

Do not store actual video/image bytes in the relational database.

```text
                 Media Service
                       |
          +------------+------------+
          |                         |
          v                         v
      Media DB                Object Storage
      metadata                actual file
```

Example database metadata:

```text
id = M123
storageKey = media/video/2026/08/M123
contentType = video/mp4
fileSize = 125000000
```

Object storage contains the actual file.

## 7. Storage Abstraction

Example interface:

```java
public interface StorageService {

    String upload(String key, MultipartFile file);

    Resource download(String key);

    void delete(String key);

    String generateAccessUrl(String key);
}
```

Business logic should depend on `StorageService`, not directly on MinIO/S3 SDK classes.

## 8. Local Development

Recommended local environment:

```text
Docker Compose
    |
    +---- Media Service
    |
    +---- MySQL
    |
    +---- MinIO
```

Example ports:

```text
Media Service :8082
MySQL         :3306
MinIO API     :9000
MinIO Console :9001
```

Use ports that do not conflict with your existing services.

## 9. Service Discovery

If using Eureka:

```yaml
spring:
  application:
    name: media-service
```

The service registers with Eureka:

```text
Media Service
      |
      v
Eureka Server
```

Eureka may display:

```text
MEDIA-SERVICE
```

## 10. API Gateway Integration

Public requests can follow:

```text
Client
  |
  | /api/v1/media/**
  v
API Gateway
  |
  | lb://MEDIA-SERVICE
  v
Media Service
```

Example route:

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: media-service
              uri: lb://MEDIA-SERVICE
              predicates:
                - Path=/api/v1/media/**
```

## 11. User Reference

The Media entity can contain:

```text
uploadedBy: Long
```

because the User Service uses `Long` IDs.

It is a logical reference, not a JPA relationship.

If user validation is needed:

```text
Media Service
      |
      | REST/OpenFeign
      v
User Service
```

Avoid unnecessary User Service calls on every operation.

## 12. Course Service Integration

### Course thumbnail

```text
Teacher
   |
   | Upload thumbnail
   v
Media Service
   |
   | returns mediaId
   v
Course Service
   |
   | stores thumbnailMediaId
   v
Course
```

### Lesson video

```text
Teacher
   |
   | Upload video
   v
Media Service
   |
   | returns mediaId
   v
Course Service
   |
   | stores mediaId
   v
Lesson
```

The Course Service does not store the actual file.

## 13. Download/Access Flow

For small files:

```text
Client
  |
  v
API Gateway
  |
  v
Media Service
  |
  v
Object Storage
  |
  v
Client
```

For large videos, a better production flow is:

```text
Client
  |
  v
Media Service
  |
  | generate presigned URL
  v
Object Storage
  |
  v
Client
```

This prevents the application server from becoming a bottleneck.

## 14. Security

```text
Identity Provider
       |
       v
JWT
       |
       v
API Gateway / Media Service
```

Authorization:

```text
Upload             -> Authenticated user
Delete             -> Owner or ADMIN
Private access     -> Authorized user
Public access      -> Explicitly public media only
```

The uploader identity must come from the authenticated principal.

## 15. Large Video Uploads

The MVP can use:

```text
MultipartFile
```

For larger production uploads, consider:

```text
Resumable uploads
Multipart object-storage uploads
Presigned upload URLs
Chunked uploads
```

Do not implement these until the basic service is working.

## 16. Future Video Processing

Future architecture:

```text
Upload
  |
  v
Object Storage
  |
  | event
  v
Kafka
  |
  v
Video Processing Worker
  |
  +--> Generate thumbnails
  +--> Transcode video
  +--> Generate multiple resolutions
  +--> Generate HLS segments
  |
  v
Object Storage
```

Kafka and transcoding are intentionally out of the MVP.

## 17. Resilience

Object storage is an external dependency.

Handle:

- Connection timeout.
- Storage unavailable.
- Upload failure.
- Download failure.

Use appropriate timeouts and carefully selected retries. Do not blindly retry large or non-idempotent operations.

## 18. Observability

Use:

```text
SLF4J
Logback
Spring Boot Actuator
```

Log:

- Upload completion/failure.
- Media deletion.
- Storage errors.
- Authorization failures.

Do not log file contents or authentication tokens.

Health endpoint:

```text
/actuator/health
```

## 19. Testing

Recommended tests:

```text
Controller Tests
      |
      v
Service Unit Tests
      |
      v
Repository Tests
      |
      v
Storage Integration Tests
```

Important cases:

- Valid image upload.
- Valid video upload.
- Unsupported file type.
- File too large.
- Media not found.
- Unauthorized deletion.
- Successful deletion.
- Storage failure.
- Metadata persistence failure.
- Media status handling.

## 20. Future Production Architecture

```text
                         Client
                           |
                           v
                    +-------------+
                    | API Gateway |
                    +------+------+
                           |
                           v
                    +-------------+
                    | Media       |
                    | Service     |
                    +------+------+
                           |
             +-------------+-------------+
             |                           |
             v                           v
        +----------+                 +---------+
        | Media DB |                 | S3/     |
        | Metadata |                 | MinIO   |
        +----------+                 +---------+
                                           |
                                           | events
                                           v
                                        Kafka
                                           |
                                           v
                                  Video Processing
                                           |
                                           v
                                      Object Store
```

The first implementation should remain much simpler than this production architecture.
