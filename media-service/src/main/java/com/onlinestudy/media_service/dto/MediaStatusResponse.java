package com.onlinestudy.media_service.dto;

import com.onlinestudy.media_service.enums.MediaStatus;
import lombok.*;

import java.util.UUID;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaStatusResponse {
    private UUID mediaId;
    private MediaStatus status;
}
