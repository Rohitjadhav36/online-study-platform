package com.onlinestudy.media_service.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaAccessResponse {

    private UUID mediaId;
    private String accessUrl;
    private LocalDateTime expiresAt;
}
