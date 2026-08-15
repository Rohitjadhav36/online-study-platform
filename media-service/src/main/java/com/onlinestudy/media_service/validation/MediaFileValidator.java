package com.onlinestudy.media_service.validation;

import com.onlinestudy.media_service.exception.FileSizeExceededException;
import com.onlinestudy.media_service.exception.InvalidMediaException;
import com.onlinestudy.media_service.exception.UnsupportedMediaTypeException;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.util.Set;

@Component
@NoArgsConstructor
public class MediaFileValidator {

    private static final long MB = 1024 * 1024;

    private static final long MAX_IMAGE_SIZE = 10 * MB;
    private static final long MAX_VIDEO_SIZE = 500 * MB;
    private static final long MAX_DOCUMENT_SIZE = 20 * MB;

    public void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidMediaException("File must not be empty");
        }

        String contentType = file.getContentType();

        if (contentType == null) {
            throw new UnsupportedMediaTypeException(
                    "Unable to determine file type"
            );
        }

        validateSize(file.getSize(), contentType);
        validateContentType(contentType);
        validateFileName(file.getOriginalFilename());
    }

    private void validateSize(long fileSize, String contentType) {

        long maxSize = switch (contentType) {

            case "image/jpeg",
                    "image/png",
                    "image/webp" -> MAX_IMAGE_SIZE;

            case "video/mp4" -> MAX_VIDEO_SIZE;

            case "application/pdf" -> MAX_DOCUMENT_SIZE;

            default -> throw new UnsupportedMediaTypeException("Unsupported media type: " + contentType);
        };

        if (fileSize > maxSize) {
            throw new FileSizeExceededException("File size exceeds the maximum allowed size");
        }
    }

    private void validateContentType(String contentType) {

        Set<String> supportedTypes = Set.of(
                "image/jpeg",
                "image/png",
                "image/webp",
                "video/mp4",
                "application/pdf"
        );

        if (!supportedTypes.contains(contentType))
        {
            throw new UnsupportedMediaTypeException("Unsupported media type: " + contentType);
        }
    }

    private void validateFileName(String fileName) {

        if (fileName == null || fileName.isBlank())
        {
            throw new InvalidMediaException("Original filename must not be empty");
        }

        if (fileName.length() > 255)
        {
            throw new InvalidMediaException("Filename is too long");
        }
    }
}