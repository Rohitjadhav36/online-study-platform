package com.onlinestudy.media_service.storage;

import io.minio.errors.MinioException;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.Duration;

public interface StorageService {

    void uploadFile(String objectKey, InputStream inputStream, long size, String contentType);

    InputStream downloadFile(String objectKey);

    void deleteFile(String objectKey);

    String generateAccessUrl(String objectKey);

    boolean exists(String objectKey);
}
