package com.onlinestudy.media_service.mapper;

import com.onlinestudy.media_service.dto.MediaResponse;
import com.onlinestudy.media_service.dto.MediaSummaryResponse;
import com.onlinestudy.media_service.entity.Media;
import org.springframework.stereotype.Component;

@Component
public class MediaMapper {

    public MediaResponse mapToMediaResponse(Media media)
    {
        MediaResponse response = new MediaResponse();
        response.setId(media.getId());
        response.setOriginalFileName(media.getOriginalFileName());
        response.setStatus(media.getStatus());
        response.setMediaType(media.getMediaType());
        response.setContentType(media.getContentType());
        response.setFileSize(media.getFileSize());
        response.setCreatedAt(media.getCreatedAt());
        return  response;
    }

    public MediaSummaryResponse mapToMediaSummaryResponse(Media media)
    {
        MediaSummaryResponse response = new MediaSummaryResponse();
        response.setId(media.getId());
        response.setOriginalFileName(media.getOriginalFileName());
        response.setMediaType(media.getMediaType());
        response.setStatus(media.getStatus());
        return response;
    }
}
