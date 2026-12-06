package com.tetraxchange.media.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MediaResponse {

    private String id;
    private String url;
    private String contentType;
    private long size;
}