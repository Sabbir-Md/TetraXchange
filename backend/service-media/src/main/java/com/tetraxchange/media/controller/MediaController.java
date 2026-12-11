package com.tetraxchange.media.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.media.dto.response.MediaResponse;
import com.tetraxchange.media.service.IMediaService;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;

@RestController
@RequestMapping("/media")
public class MediaController {

    @Resource
    private IMediaService mediaService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Result<MediaResponse>> upload(
            @RequestParam("file") MultipartFile file) throws IOException {

        MediaResponse media = mediaService.upload(file);
        return ResponseEntity.created(URI.create(media.getUrl()))
                .body(Result.success(media));
    }

    @GetMapping("/{id}")
    public ResponseEntity<org.springframework.core.io.Resource> findById(
            @PathVariable("id") String id) {

        var image = mediaService.findById(id);
        MediaType contentType = id.endsWith(".jpg") ? MediaType.IMAGE_JPEG : MediaType.IMAGE_PNG;

        return ResponseEntity.ok()
                .contentType(contentType)
                .header("X-Content-Type-Options", "nosniff")
                .body(image);
    }
}