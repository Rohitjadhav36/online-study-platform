package com.onlinestudy.media_service.controller;

import com.onlinestudy.media_service.dto.*;
import com.onlinestudy.media_service.service.MediaService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private final MediaService service;

    public MediaController(MediaService service)
    {
        this.service = service;
    }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponse> uploadMedia(@RequestParam("file") MultipartFile file, @RequestParam("uploadedBy") Long uploadedBy)
    {
        MediaResponse response = service.upload(file, uploadedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{mediaId}")
    public ResponseEntity<MediaResponse> getFileInfoById(@PathVariable UUID mediaId)
    {
        return ResponseEntity.ok(service.getFileInfoById(mediaId));
    }

    @GetMapping("/{mediaId}/access")
    public ResponseEntity<MediaAccessResponse> getAccessUrl(@PathVariable UUID mediaId)
    {
        return ResponseEntity.ok(service.getAccessUrl(mediaId));
    }

    @GetMapping("/{mediaId}/status")
    public ResponseEntity<MediaStatusResponse> getMediaStatus(@PathVariable UUID mediaId)
    {
        return ResponseEntity.ok(service.getMediaStatus(mediaId));
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<Void> deleteMedia(@PathVariable UUID mediaId)
    {
        service.deleteFile(mediaId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/uploadedby/{uploadedBy}")
    public ResponseEntity<Page<MediaSummaryResponse>> getMediaUploadedBy(@PathVariable Long uploadedBy, Pageable pageable)
    {
        return ResponseEntity.ok(service.getAllMediaBy(uploadedBy, pageable));
    }

    @GetMapping("/{mediaId}/download")
    public ResponseEntity<Resource> downloadMedia(@PathVariable UUID mediaId)
    {
        MediaDownloadResponse response = service.downloadFile(mediaId);

        InputStreamResource resource = new InputStreamResource(response.getInputStream());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(response.getContentType()))
                .contentLength(response.getFileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + response.getFileName() +
                                "\"")
                .body(resource);
    }
}
