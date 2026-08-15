package com.onlinestudy.media_service.dto;

import com.onlinestudy.media_service.enums.MediaStatus;
import com.onlinestudy.media_service.enums.MediaType;
import lombok.*;

import java.util.UUID;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaSummaryResponse {

    private UUID id;

    private String originalFileName;

    private MediaType mediaType;

    private MediaStatus status;
}
