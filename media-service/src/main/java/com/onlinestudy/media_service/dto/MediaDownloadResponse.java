package com.onlinestudy.media_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.InputStream;

@Getter
@AllArgsConstructor
public class MediaDownloadResponse {

    private final InputStream inputStream;
    private final String fileName;
    private final String contentType;
    private final Long fileSize;
}