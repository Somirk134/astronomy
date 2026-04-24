package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.WorkCategory;
import com.tianwen.astronomy.mapper.WorkCategoryMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/work-categories")
@RequiredArgsConstructor
public class AdminWorkCategoryController {

    private final WorkCategoryMapper workCategoryMapper;

    @GetMapping
    public ApiResponse<List<WorkCategory>> list() {
        return ApiResponse.ok(workCategoryMapper.selectList(new LambdaQueryWrapper<WorkCategory>()
                .orderByAsc(WorkCategory::getSortOrder)
                .orderByAsc(WorkCategory::getId)));
    }

    @PostMapping
    public ApiResponse<WorkCategory> create(@RequestBody WorkCategory category) {
        category.setId(null);
        category.setSortOrder(category.getSortOrder() == null ? 0 : category.getSortOrder());
        workCategoryMapper.insert(category);
        return ApiResponse.ok(category);
    }

    @PutMapping("/{id}")
    public ApiResponse<WorkCategory> update(@PathVariable Long id, @RequestBody WorkCategory category) {
        if (workCategoryMapper.selectById(id) == null) {
            throw new BusinessException("Work category not found");
        }
        category.setId(id);
        workCategoryMapper.updateById(category);
        return ApiResponse.ok(workCategoryMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        workCategoryMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

