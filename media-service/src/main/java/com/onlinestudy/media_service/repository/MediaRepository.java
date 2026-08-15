package com.onlinestudy.media_service.repository;

import com.onlinestudy.media_service.dto.MediaResponse;
import com.onlinestudy.media_service.entity.Media;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MediaRepository extends JpaRepository<Media, UUID> {

    Page<Media> findByUploadedBy(Long uploadedBy, Pageable pageable);
}
