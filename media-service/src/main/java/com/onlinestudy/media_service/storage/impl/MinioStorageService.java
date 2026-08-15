package com.onlinestudy.media_service.storage.impl;

import com.onlinestudy.media_service.exception.StorageException;
import com.onlinestudy.media_service.storage.StorageService;
import io.minio.*;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MinioStorageService implements StorageService {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    @Override
    public void uploadFile(String objectKey, InputStream inputStream, long size, String contentType) {
        long minusone = -1;
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(properties.getBucketName())
                            .object(objectKey)
                            .stream(inputStream, size, minusone)
                            .contentType(contentType)
                            .build()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to upload media", e);
        }
    }

    @Override
    public InputStream downloadFile(String objectKey) {

        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(properties.getBucketName())
                            .object(objectKey)
                            .build()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to download media", e);
        }
    }

    @Override
    public void deleteFile(String objectKey) {

        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(properties.getBucketName())
                            .object(objectKey)
                            .build()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete media", e);
        }
    }

    @Override
    public boolean exists(String objectKey) {

        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(properties.getBucketName())
                            .object(objectKey)
                            .build()
            );

            return true;

        } catch (Exception e) {
            return false;
        }
    }
    @Override
    public String generateAccessUrl(String objectKey) {

        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Http.Method.GET)
                            .bucket(properties.getBucketName())
                            .object(objectKey)
                            .expiry(1, TimeUnit.HOURS)
                            .build()
            );

        }
        catch (MinioException e) {
            throw new StorageException("Failed to generate media access URL", e);
        } catch (Exception e) {
            throw new StorageException("Unexpected error while generating media access URL", e);
        }
    }
}