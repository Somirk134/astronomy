package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ResourceFile;
import com.tianwen.astronomy.mapper.ResourceFileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/resources")
@RequiredArgsConstructor
public class AdminResourceController {

    private final ResourceFileMapper resourceFileMapper;

    @GetMapping
    public ApiResponse<PageResponse<ResourceFile>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<ResourceFile> result = resourceFileMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ResourceFile>()
                        .eq(categoryId != null, ResourceFile::getCategoryId, categoryId)
                        .eq(StringUtils.hasText(status), ResourceFile::getStatus, status)
                        .like(StringUtils.hasText(keyword), ResourceFile::getTitle, keyword)
                        .orderByAsc(ResourceFile::getSortOrder)
                        .orderByDesc(ResourceFile::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<ResourceFile> detail(@PathVariable Long id) {
        ResourceFile resource = resourceFileMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException("Resource not found");
        }
        return ApiResponse.ok(resource);
    }

    @PostMapping
    public ApiResponse<ResourceFile> create(@RequestBody ResourceFile resource) {
        resource.setId(null);
        resource.setStatus(StringUtils.hasText(resource.getStatus()) ? resource.getStatus() : AppConstants.STATUS_PUBLISHED);
        resource.setSortOrder(resource.getSortOrder() == null ? 0 : resource.getSortOrder());
        resource.setDownloadCount(resource.getDownloadCount() == null ? 0 : resource.getDownloadCount());
        resourceFileMapper.insert(resource);
        return ApiResponse.ok(resource);
    }

    @PutMapping("/{id}")
    public ApiResponse<ResourceFile> update(@PathVariable Long id, @RequestBody ResourceFile resource) {
        if (resourceFileMapper.selectById(id) == null) {
            throw new BusinessException("Resource not found");
        }
        resource.setId(id);
        resourceFileMapper.updateById(resource);
        return ApiResponse.ok(resourceFileMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        resourceFileMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

