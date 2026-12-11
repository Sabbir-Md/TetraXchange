package com.tetraxchange.media.service;

import com.tetraxchange.media.dto.response.MediaResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IMediaService {

    MediaResponse upload(MultipartFile file) throws IOException;

    Resource findById(String id);
}