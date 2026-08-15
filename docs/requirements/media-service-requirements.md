# Media Service — Requirements Specification

**Project:** Online Study Platform  
**Service:** Media Service  
**API Version:** v1  
**Status:** Development

## 1. Purpose

The Media Service manages media assets used by the online study platform.

It is responsible for uploading media, storing metadata, storing actual files in object storage, generating media identifiers, retrieving metadata, providing controlled access, deleting media, and tracking processing status.

Other services such as Course Service store only a `mediaId` reference and do not own the actual file.

## 2. Responsibilities

- Upload media files.
- Validate file type and size.
- Classify media as IMAGE, VIDEO, or DOCUMENT.
- Generate unique media IDs.
- Store media metadata.
- Store actual files in object storage.
- Retrieve media metadata.
- Provide controlled media access/download.
- Delete media when authorized.
- Track media processing status.
- Provide health and operational endpoints.

## 3. Out of Scope

The Media Service does not own:

- Courses.
- Lessons.
- Teachers.
- Students.
- Enrollments.
- Payments.
- Course curriculum.
- User profiles.

Actual course/lesson ownership remains in Course Service.

## 4. Supported Media Types

Initial MVP:

```text
IMAGE
VIDEO
DOCUMENT
```

Examples:

- IMAGE: JPEG, PNG, WebP.
- VIDEO: MP4.
- DOCUMENT: PDF.

Additional formats can be added later.

## 5. Media Lifecycle

```text
UPLOADING
    |
    v
PROCESSING
    |
    v
READY
```

Failure:

```text
PROCESSING -> FAILED
```

Deletion may result in:

```text
DELETED
```

For the first MVP, an upload can move directly from `UPLOADING` to `READY` after successful storage.

## 6. Upload Requirements

The service must:

1. Receive a multipart file.
2. Validate the file.
3. Determine the media type.
4. Generate a unique media ID.
5. Generate a safe storage key.
6. Store the file in object storage.
7. Store metadata in the Media database.
8. Return the media ID and metadata.

The original filename must not be used directly as the object-storage key.

## 7. Validation

Validate:

- File exists.
- File size is within the configured limit.
- MIME/content type is supported.
- Extension is compatible with detected content type.
- Filename length is acceptable.
- Storage operation succeeds.

The server should not blindly trust a client-provided `Content-Type`.

## 8. Initial File Size Limits

Recommended starting limits:

```text
IMAGE    -> 10 MB
DOCUMENT -> 20 MB
VIDEO    -> 500 MB
```

These should be configurable.

Large video uploads can later use multipart/resumable or direct-to-object-storage uploads.

## 9. Access and Authorization

The MVP should support:

- Upload media.
- Get media metadata.
- Get media access information.
- Download/access media.
- Delete media.
- Check media status.

Recommended authorization:

```text
Upload              -> authenticated user
Read private media  -> authorized user
Delete              -> owner or ADMIN
Public media        -> public only when explicitly configured
```

The service must derive the uploader from the authenticated identity rather than trusting a client-supplied user ID.

## 10. Ownership Reference

The media record should contain the ID of the user who uploaded it.

Because the User Service currently uses `Long` user IDs:

```text
uploadedBy -> Long
```

This is a logical reference, not a cross-database foreign key.

## 11. Storage

Actual files must not be stored in MySQL as large BLOBs.

Use:

```text
Media Service
      |
      +---- Media Database
      |       └── metadata
      |
      +---- Object Storage
              └── actual files
```

MinIO can be used locally because it is S3-compatible. Production can use S3 or another compatible object store.

## 12. Deletion

When deleting media:

1. Validate authorization.
2. Remove the object from storage.
3. Remove or mark the metadata according to the deletion policy.
4. Handle storage/database failures explicitly.

Cross-service references such as `Course.thumbnailMediaId` must be considered before permanent deletion.

## 13. Inter-Service Integration

The Media Service can be referenced by:

- Course Service for course thumbnails.
- Course Service for lesson videos.
- Future services for documents and other learning assets.

It must not access another service's database directly.

## 14. MVP Scope

Initial implementation:

- Media entity.
- Media repository.
- Upload API.
- Metadata API.
- Access/download API.
- Delete API.
- Status API.
- Object-storage integration.
- File validation.
- Media type classification.
- UUID media IDs.
- Basic authorization.
- Global exception handling.
- Actuator health endpoint.

Do not implement HLS, transcoding, CDN, resumable uploads, or advanced video processing in the first MVP.
