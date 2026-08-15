package com.onlinestudy.media_service.service.impl;

import com.onlinestudy.media_service.dto.*;
import com.onlinestudy.media_service.entity.Media;
import com.onlinestudy.media_service.enums.MediaStatus;
import com.onlinestudy.media_service.enums.MediaType;
import com.onlinestudy.media_service.exception.MediaNotFoundException;
import com.onlinestudy.media_service.exception.UnsupportedMediaTypeException;
import com.onlinestudy.media_service.mapper.MediaMapper;
import com.onlinestudy.media_service.repository.MediaRepository;
import com.onlinestudy.media_service.service.MediaService;
import com.onlinestudy.media_service.storage.StorageService;
import com.onlinestudy.media_service.storage.impl.ObjectKeyGenerator;
import com.onlinestudy.media_service.validation.MediaFileValidator;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class MediaServiceImpl implements MediaService {

    private MediaRepository mediaRepository;

    private final StorageService storageService;

    private final MediaFileValidator fileValidator;

    private final ObjectKeyGenerator keyGenerator;

    private final MediaMapper mapper;
    public MediaResponse upload(MultipartFile file, Long uploadedBy)
    {
        // 1. Validate file
        fileValidator.validate(file);

        // 2. Generate media ID
        UUID mediaId = UUID.randomUUID();

        // Get File Info
        String originalFileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        Long fileSize = file.getSize();

        // 3. Identify Media Type
        MediaType mediaType = determineMediaType(contentType);

        // 4. Generate object key
        String objectKey = keyGenerator.generate(mediaId, mediaType, originalFileName);

        // 5. Upload to MinIO
         try {
             storageService.uploadFile(objectKey, file.getInputStream(), fileSize, contentType);
         }
         catch (Exception e)
         {
             throw new RuntimeException("File upload failed");
         }


        // 6. Save metadata in MySQL Database
        Media savedMetadata = saveMetadata(mediaId, uploadedBy, mediaType, originalFileName,
          objectKey, contentType, fileSize);

        // Map into Media Response
        MediaResponse response = mapper.mapToMediaResponse(savedMetadata);

        return response;
    }

    private Media saveMetadata(UUID mediaId, Long uploadedBy, MediaType mediaType, String originalFileName,
    String storageKey,String contentType, Long fileSize)
    {
        Media newFile = new Media();
        newFile.setId(mediaId);
        newFile.setUploadedBy(uploadedBy);
        newFile.setStorageKey(storageKey);
        newFile.setOriginalFileName(originalFileName);
        newFile.setContentType(contentType);
        newFile.setFileSize(fileSize);
        newFile.setMediaType(mediaType);
        newFile.setStatus(MediaStatus.READY);

        Media savedFile = mediaRepository.save(newFile);
        return  savedFile;
    }
    private MediaType determineMediaType(String contentType) {

        return switch (contentType) {

            case "image/jpeg",
                    "image/png",
                    "image/webp" -> MediaType.IMAGE;

            case "video/mp4" -> MediaType.VIDEO;

            case "application/pdf" -> MediaType.DOCUMENT;

            default -> throw new UnsupportedMediaTypeException("Unsupported media type: " + contentType);
        };
    }

    @Override
    public MediaDownloadResponse downloadFile(UUID mediaId) {
        Media media = mediaRepository.findById(mediaId).orElseThrow(()-> new MediaNotFoundException("File Not Found"));
        InputStream inputStream = storageService.downloadFile(media.getStorageKey());

        return new MediaDownloadResponse(inputStream, media.getOriginalFileName(), media.getContentType(),
                media.getFileSize());
    }

    @Override
    public void deleteFile(UUID mediaId) {
        Media media = mediaRepository.findById(mediaId).orElseThrow(()-> new MediaNotFoundException("File Not Found"));
        storageService.deleteFile(media.getStorageKey());
    }

    @Override
    public MediaResponse getFileInfoById(UUID mediaId) {
        Media media = mediaRepository.findById(mediaId).orElseThrow(()-> new MediaNotFoundException("File Not Found"));
        return mapper.mapToMediaResponse(media);
    }

    @Override
    public MediaAccessResponse getAccessUrl(UUID mediaId){
        Media media = mediaRepository.findById(mediaId).orElseThrow(()-> new MediaNotFoundException("File Not Found"));
        Duration expiry = Duration.ofHours(1);

        String accessUrl = storageService.generateAccessUrl(media.getStorageKey());

        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);

        MediaAccessResponse mediaAccessResponse = new MediaAccessResponse(mediaId, accessUrl, expiresAt);
        return mediaAccessResponse;

    }

    @Override
    public MediaStatusResponse getMediaStatus(UUID mediaId) {
        Media media = mediaRepository.findById(mediaId).orElseThrow(()-> new MediaNotFoundException("File Not Found"));
        return new MediaStatusResponse(media.getId(), media.getStatus());
    }

    @Override
    public Page<MediaSummaryResponse> getAllMediaBy(Long uploadedBy, Pageable pageable) {
        return mediaRepository.findByUploadedBy(uploadedBy, pageable)
                .map(mapper::mapToMediaSummaryResponse);

    }
}
