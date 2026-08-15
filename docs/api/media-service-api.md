# Media Service — API Specification

**Project:** Online Study Platform  
**Service:** Media Service  
**API Version:** v1  
**Base Path:** `/api/v1/media`  
**Status:** Development

## 1. Upload Media

```http
POST /api/v1/media
Content-Type: multipart/form-data
```

**Authorization:** Authenticated user.

Multipart field:

```text
file
```

Example response:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "originalFileName": "spring-boot-thumbnail.png",
  "mediaType": "IMAGE",
  "contentType": "image/png",
  "fileSize": 245678,
  "status": "READY",
  "createdAt": "2026-08-14T12:00:00Z"
}
```

Status: `201 Created`.

## 2. Get Media Metadata

```http
GET /api/v1/media/{mediaId}
```

Response:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "originalFileName": "spring-boot-thumbnail.png",
  "mediaType": "IMAGE",
  "contentType": "image/png",
  "fileSize": 245678,
  "status": "READY",
  "createdAt": "2026-08-14T12:00:00Z",
  "updatedAt": "2026-08-14T12:00:00Z"
}
```

## 3. Get Media Access Information

```http
GET /api/v1/media/{mediaId}/access
```

Response:

```json
{
  "mediaId": "550e8400-e29b-41d4-a716-446655440000",
  "accessUrl": "https://storage.example/media/...",
  "expiresAt": "2026-08-14T13:00:00Z"
}
```

For the MVP, this can instead return an application-controlled download endpoint.

## 4. Download Media

```http
GET /api/v1/media/{mediaId}/download
```

The response streams the actual file using its stored content type.

For large videos, direct object-storage access/presigned URLs are preferable.

## 5. Delete Media

```http
DELETE /api/v1/media/{mediaId}
```

**Authorization:** Owner or ADMIN.

Response:

```text
204 No Content
```

## 6. Get Media Status

```http
GET /api/v1/media/{mediaId}/status
```

Response:

```json
{
  "mediaId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "READY"
}
```

Possible statuses:

```text
UPLOADING
PROCESSING
READY
FAILED
DELETED
```

## 7. List My Media

Optional MVP endpoint:

```http
GET /api/v1/media?page=0&size=20
```

Returns media uploaded by the authenticated user.

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

## 8. DTOs

Do not expose the JPA entity directly.

Recommended DTOs:

```text
MediaResponse
MediaAccessResponse
MediaStatusResponse
MediaSummaryResponse
```

## 9. HTTP Status Codes

| Situation | Status |
|---|---:|
| Successful GET | 200 |
| Successful upload | 201 |
| Successful DELETE | 204 |
| Invalid request | 400 |
| Unauthenticated | 401 |
| Forbidden | 403 |
| Media not found | 404 |
| File too large | 413 |
| Unsupported media type | 415 |
| Conflict | 409 |
| Server error | 500 |

## 10. Error Response

```json
{
  "timestamp": "2026-08-14T12:00:00Z",
  "status": 404,
  "error": "MEDIA_NOT_FOUND",
  "message": "Media not found.",
  "path": "/api/v1/media/550e8400-e29b-41d4-a716-446655440000"
}
```

## 11. Course Service Integration

After an upload:

```text
Media Service -> mediaId
```

Course Service can store:

```text
thumbnailMediaId = mediaId
```

Lesson can store:

```text
mediaId = mediaId
```

The Course Service does not store the actual file.

## 12. Future APIs

Possible future APIs:

```text
POST /api/v1/media/{mediaId}/process
POST /api/v1/media/{mediaId}/thumbnail
GET  /api/v1/media/{mediaId}/stream
POST /api/v1/media/uploads/initiate
POST /api/v1/media/uploads/{uploadId}/complete
```

Add these only when the corresponding feature is implemented.
