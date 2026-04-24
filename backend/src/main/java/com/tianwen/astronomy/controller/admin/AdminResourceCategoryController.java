package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ResourceCategory;
import com.tianwen.astronomy.mapper.ResourceCategoryMapper;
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
@RequestMapping("/api/admin/resource-categories")
@RequiredArgsConstructor
public class AdminResourceCategoryController {

    private final ResourceCategoryMapper resourceCategoryMapper;

    @GetMapping
    public ApiResponse<List<ResourceCategory>> list() {
        return ApiResponse.ok(resourceCategoryMapper.selectList(new LambdaQueryWrapper<ResourceCategory>()
                .orderByAsc(ResourceCategory::getSortOrder)
                .orderByAsc(ResourceCategory::getId)));
    }

    @PostMapping
    public ApiResponse<ResourceCategory> create(@RequestBody ResourceCategory category) {
        category.setId(null);
        category.setSortOrder(category.getSortOrder() == null ? 0 : category.getSortOrder());
        resourceCategoryMapper.insert(category);
        return ApiResponse.ok(category);
    }

    @PutMapping("/{id}")
    public ApiResponse<ResourceCategory> update(@PathVariable Long id, @RequestBody ResourceCategory category) {
        if (resourceCategoryMapper.selectById(id) == null) {
            throw new BusinessException("Resource category not found");
        }
        category.setId(id);
        resourceCategoryMapper.updateById(category);
        return ApiResponse.ok(resourceCategoryMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        resourceCategoryMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

