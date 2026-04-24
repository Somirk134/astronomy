package com.tianwen.astronomy.service;

import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.config.AppProperties;
import com.tianwen.astronomy.dto.FileUploadResponse;
import com.tianwen.astronomy.entity.FileInfo;
import com.tianwen.astronomy.mapper.FileInfoMapper;
import com.tianwen.astronomy.util.SecurityUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final AppProperties appProperties;
    private final FileInfoMapper fileInfoMapper;

    public FileUploadResponse upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File must not be empty");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null
                ? "unknown"
                : file.getOriginalFilename());
        String extension = extensionOf(originalName);
        validateExtension(extension);

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path baseDir = Path.of(appProperties.getUpload().getBaseDir()).toAbsolutePath().normalize();
        Path targetDir = baseDir.resolve(datePath).normalize();
        Path target = targetDir.resolve(storedName).normalize();

        if (!target.startsWith(baseDir)) {
            throw new BusinessException("Invalid upload path");
        }

        try {
            Files.createDirectories(targetDir);
            file.transferTo(target);
        } catch (IOException ex) {
            throw new BusinessException("Failed to store file");
        }

        String publicPrefix = appProperties.getUpload().getPublicPrefix();
        String url = publicPrefix + "/" + datePath.replace("\\", "/") + "/" + storedName;

        FileInfo info = new FileInfo();
        info.setOriginalName(originalName);
        info.setStoredName(storedName);
        info.setFileUrl(url);
        info.setFilePath(target.toString());
        info.setFileSize(file.getSize());
        info.setContentType(file.getContentType());
        info.setBizType(bizType);
        info.setUploadedBy(SecurityUtils.currentAdminId());
        fileInfoMapper.insert(info);

        return new FileUploadResponse(info.getId(), originalName, url, file.getSize(), file.getContentType());
    }

    private String extensionOf(String originalName) {
        int index = originalName.lastIndexOf('.');
        if (index < 0 || index == originalName.length() - 1) {
            throw new BusinessException("File extension is required");
        }
        return originalName.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private void validateExtension(String extension) {
        Set<String> allowed = appProperties.getUpload().getAllowedExtensions().stream()
                .map(item -> item.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        if (!allowed.isEmpty() && !allowed.contains(extension)) {
            throw new BusinessException("Unsupported file extension: " + extension);
        }
    }
}

