package com.onlinestudy.media_service.storage.impl;

import com.onlinestudy.media_service.enums.MediaType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class ObjectKeyGenerator {

    public String generate(UUID mediaId, MediaType mediaType, String originalFileName)
    {

        String extension = getExtension(originalFileName);

        LocalDate now = LocalDate.now();

        String folder = switch (mediaType) {
            case IMAGE -> "images";
            case VIDEO -> "videos";
            case DOCUMENT -> "documents";
        };

        return String.format(
                "%s/%d/%02d/%02d/%s%s",
                folder,
                now.getYear(),
                now.getMonthValue(),
                now.getDayOfMonth(),
                mediaId,
                extension
        );
    }

    private String getExtension(String fileName) {
        int index = fileName.lastIndexOf('.');

        if (index == -1) {
            return "";
        }

        return fileName.substring(index).toLowerCase();
    }
}