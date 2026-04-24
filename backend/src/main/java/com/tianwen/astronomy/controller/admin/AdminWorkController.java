package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.Work;
import com.tianwen.astronomy.mapper.WorkMapper;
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
@RequestMapping("/api/admin/works")
@RequiredArgsConstructor
public class AdminWorkController {

    private final WorkMapper workMapper;

    @GetMapping
    public ApiResponse<PageResponse<Work>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "12") long size
    ) {
        Page<Work> result = workMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Work>()
                .eq(categoryId != null, Work::getCategoryId, categoryId)
                .eq(StringUtils.hasText(status), Work::getStatus, status)
                .like(StringUtils.hasText(keyword), Work::getTitle, keyword)
                .orderByAsc(Work::getSortOrder)
                .orderByDesc(Work::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<Work> detail(@PathVariable Long id) {
        Work work = workMapper.selectById(id);
        if (work == null) {
            throw new BusinessException("Work not found");
        }
        return ApiResponse.ok(work);
    }

    @PostMapping
    public ApiResponse<Work> create(@RequestBody Work work) {
        work.setId(null);
        work.setStatus(StringUtils.hasText(work.getStatus()) ? work.getStatus() : AppConstants.STATUS_PUBLISHED);
        work.setIsRecommended(work.getIsRecommended() == null ? 0 : work.getIsRecommended());
        work.setSortOrder(work.getSortOrder() == null ? 0 : work.getSortOrder());
        workMapper.insert(work);
        return ApiResponse.ok(work);
    }

    @PutMapping("/{id}")
    public ApiResponse<Work> update(@PathVariable Long id, @RequestBody Work work) {
        if (workMapper.selectById(id) == null) {
            throw new BusinessException("Work not found");
        }
        work.setId(id);
        workMapper.updateById(work);
        return ApiResponse.ok(workMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        workMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

