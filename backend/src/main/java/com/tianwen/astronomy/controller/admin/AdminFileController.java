package com.tianwen.astronomy.controller.admin;

import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.dto.FileUploadResponse;
import com.tianwen.astronomy.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/files")
@RequiredArgsConstructor
public class AdminFileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ApiResponse<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "bizType", required = false) String bizType
    ) {
        return ApiResponse.ok(fileStorageService.upload(file, bizType));
    }
}

