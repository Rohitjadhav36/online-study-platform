# Media Service — Database Design

**Project:** Online Study Platform  
**Service:** Media Service  
**Database:** Media Service Database  
**Status:** Development

## 1. Database Ownership

The Media Service owns its own database.

Other services must not directly query or modify its tables.

The database stores media metadata, not actual file bytes.

## 2. Initial Table

The MVP needs one main table:

```text
media
```

Processing-job and upload-session tables can be added later.

## 3. media Table

| Column | Type | Constraints | Description |
|---|---|---|---|
| id | UUID | PK | Media identifier |
| uploaded_by | BIGINT | NOT NULL | User Service user ID |
| original_file_name | VARCHAR(255) | NOT NULL | Original filename |
| storage_key | VARCHAR(500) | NOT NULL, UNIQUE | Object-storage key |
| media_type | VARCHAR(30) | NOT NULL | IMAGE/VIDEO/DOCUMENT |
| content_type | VARCHAR(100) | NOT NULL | MIME type |
| file_size | BIGINT | NOT NULL | Size in bytes |
| status | VARCHAR(30) | NOT NULL | Processing status |
| created_at | TIMESTAMP | NOT NULL | Creation timestamp |
| updated_at | TIMESTAMP | NOT NULL | Modification timestamp |

## 4. uploaded_by

User Service uses:

```text
User.id = Long
```

Therefore:

```text
media.uploaded_by = BIGINT
```

This is only a logical reference:

```text
Media DB
media.uploaded_by
       |
       v
User Service
User.id
```

There is no cross-service database foreign key.

## 5. storage_key

The database stores an internal object-storage key rather than a permanent public URL.

Example:

```text
media/video/2026/08/14/550e8400-e29b-41d4-a716-446655440000
```

The service can use the key to generate a controlled access URL.

## 6. Why not store files in MySQL?

Do not store course videos and large media as database BLOBs.

Use:

```text
Media DB
    -> metadata

Object Storage
    -> actual files
```

Object storage is designed for large binary objects.

## 7. Media Status

Recommended values:

```text
UPLOADING
PROCESSING
READY
FAILED
DELETED
```

The MVP can normally use:

```text
UPLOAD -> READY
```

with `PROCESSING` introduced when asynchronous processing is added.

## 8. Media Type

```text
IMAGE
VIDEO
DOCUMENT
```

## 9. Indexes

Recommended indexes:

```text
uploaded_by
media_type
status
created_at
```

`storage_key` should have a unique constraint/index.

## 10. Primary Key

Use UUID:

```java
@Id
@GeneratedValue(strategy = GenerationType.UUID)
private UUID id;
```

Do not use IDs such as:

```text
MEDIA-001
MEDIA-002
```

as primary keys.

## 11. Object Storage Key

Recommended format:

```text
media/{mediaType}/{year}/{month}/{day}/{mediaId}
```

Example:

```text
media/video/2026/08/14/550e8400-e29b-41d4-a716-446655440000
```

The object key is independent of the database primary-key strategy.

## 12. Deletion Consistency

Database and object storage are separate systems.

A delete is not one ACID transaction across both.

Recommended MVP sequence:

```text
Validate authorization
        |
        v
Delete object from storage
        |
        v
Delete metadata
```

A production implementation can later use an outbox/retry strategy for reliable cleanup.

## 13. Future Tables

### media_processing_jobs

Possible columns:

```text
id
media_id
job_type
status
started_at
completed_at
error_message
```

Useful for transcoding, thumbnail generation, and metadata extraction.

### upload_sessions

Possible columns:

```text
id
media_id
status
expires_at
created_at
```

Useful for resumable/multipart uploads.

These are not required for the MVP.

## 14. ER Diagram

```text
+---------------------------+
|          media            |
+---------------------------+
| PK id                     |
| uploaded_by               | ---> User Service
| original_file_name        |
| storage_key               |
| media_type                |
| content_type              |
| file_size                 |
| status                    |
| created_at                |
| updated_at                |
+---------------------------+
             |
             | storage_key
             v
      +----------------+
      | Object Storage |
      +----------------+
      | Actual files   |
      | videos         |
      | images         |
      | documents      |
      +----------------+
```

## 15. Future Course Integration

Later, Course Service may contain:

```text
courses.thumbnail_media_id
lessons.media_id
```

These are logical service references, not cross-database foreign keys.
