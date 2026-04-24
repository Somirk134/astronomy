package com.tianwen.astronomy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FileUploadResponse {

    private Long id;
    private String originalName;
    private String url;
    private Long size;
    private String contentType;
}

