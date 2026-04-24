package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.entity.Work;
import com.tianwen.astronomy.entity.WorkCategory;
import com.tianwen.astronomy.mapper.WorkCategoryMapper;
import com.tianwen.astronomy.mapper.WorkMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/works")
@RequiredArgsConstructor
public class PortalWorkController {

    private final WorkMapper workMapper;
    private final WorkCategoryMapper workCategoryMapper;

    @GetMapping("/categories")
    public ApiResponse<List<WorkCategory>> categories() {
        return ApiResponse.ok(workCategoryMapper.selectList(new LambdaQueryWrapper<WorkCategory>()
                .orderByAsc(WorkCategory::getSortOrder)
                .orderByAsc(WorkCategory::getId)));
    }

    @GetMapping
    public ApiResponse<PageResponse<Work>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "12") long size
    ) {
        Page<Work> result = workMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Work>()
                .eq(Work::getStatus, AppConstants.STATUS_PUBLISHED)
                .eq(categoryId != null, Work::getCategoryId, categoryId)
                .like(StringUtils.hasText(keyword), Work::getTitle, keyword)
                .orderByAsc(Work::getSortOrder)
                .orderByDesc(Work::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }
}

