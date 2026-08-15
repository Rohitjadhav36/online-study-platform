package com.onlinestudy.media_service.dto;

import com.onlinestudy.media_service.enums.MediaStatus;
import com.onlinestudy.media_service.enums.MediaType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.UUID;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaResponse {

    private UUID id;

    private String originalFileName;

    private MediaType mediaType;

    private String contentType;

    private Long fileSize;

    private MediaStatus status;

    private LocalDateTime createdAt;

}
