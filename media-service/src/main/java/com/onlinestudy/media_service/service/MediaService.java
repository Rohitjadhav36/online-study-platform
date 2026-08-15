package com.onlinestudy.media_service.service;

import com.onlinestudy.media_service.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.util.UUID;

public interface MediaService {

    public MediaResponse upload(MultipartFile file, Long uploadedBy);

    public MediaDownloadResponse downloadFile(UUID mediaId);

    public void deleteFile(UUID mediaId);

    public MediaResponse getFileInfoById(UUID mediaId);

    public MediaAccessResponse getAccessUrl(UUID mediaId);

    public MediaStatusResponse getMediaStatus(UUID mediaId);

    public Page<MediaSummaryResponse> getAllMediaBy(Long uploadedBy, Pageable pageable);


}
