package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ResourceCategory;
import com.tianwen.astronomy.entity.ResourceFile;
import com.tianwen.astronomy.mapper.ResourceCategoryMapper;
import com.tianwen.astronomy.mapper.ResourceFileMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/resources")
@RequiredArgsConstructor
public class PortalResourceController {

    private final ResourceCategoryMapper resourceCategoryMapper;
    private final ResourceFileMapper resourceFileMapper;

    @GetMapping("/categories")
    public ApiResponse<List<ResourceCategory>> categories() {
        return ApiResponse.ok(resourceCategoryMapper.selectList(new LambdaQueryWrapper<ResourceCategory>()
                .orderByAsc(ResourceCategory::getSortOrder)
                .orderByAsc(ResourceCategory::getId)));
    }

    @GetMapping
    public ApiResponse<PageResponse<ResourceFile>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<ResourceFile> result = resourceFileMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ResourceFile>()
                        .eq(ResourceFile::getStatus, AppConstants.STATUS_PUBLISHED)
                        .eq(categoryId != null, ResourceFile::getCategoryId, categoryId)
                        .like(StringUtils.hasText(keyword), ResourceFile::getTitle, keyword)
                        .orderByAsc(ResourceFile::getSortOrder)
                        .orderByDesc(ResourceFile::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}/download")
    public ApiResponse<ResourceFile> download(@PathVariable Long id) {
        ResourceFile file = resourceFileMapper.selectById(id);
        if (file == null || !AppConstants.STATUS_PUBLISHED.equals(file.getStatus())) {
            throw new BusinessException("Resource not found");
        }
        resourceFileMapper.update(null, new LambdaUpdateWrapper<ResourceFile>()
                .eq(ResourceFile::getId, id)
                .setSql("download_count = download_count + 1"));
        file.setDownloadCount(file.getDownloadCount() == null ? 1 : file.getDownloadCount() + 1);
        return ApiResponse.ok(file);
    }
}

