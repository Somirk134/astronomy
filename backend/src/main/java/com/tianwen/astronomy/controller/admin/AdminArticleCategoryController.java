package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ArticleCategory;
import com.tianwen.astronomy.mapper.ArticleCategoryMapper;
import java.util.List;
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
@RequestMapping("/api/admin/article-categories")
@RequiredArgsConstructor
public class AdminArticleCategoryController {

    private final ArticleCategoryMapper articleCategoryMapper;

    @GetMapping
    public ApiResponse<List<ArticleCategory>> list(@RequestParam(required = false) String type) {
        return ApiResponse.ok(articleCategoryMapper.selectList(new LambdaQueryWrapper<ArticleCategory>()
                .eq(StringUtils.hasText(type), ArticleCategory::getCategoryType, type)
                .orderByAsc(ArticleCategory::getSortOrder)
                .orderByAsc(ArticleCategory::getId)));
    }

    @PostMapping
    public ApiResponse<ArticleCategory> create(@RequestBody ArticleCategory category) {
        category.setId(null);
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        articleCategoryMapper.insert(category);
        return ApiResponse.ok(category);
    }

    @PutMapping("/{id}")
    public ApiResponse<ArticleCategory> update(@PathVariable Long id, @RequestBody ArticleCategory category) {
        if (articleCategoryMapper.selectById(id) == null) {
            throw new BusinessException("Article category not found");
        }
        category.setId(id);
        articleCategoryMapper.updateById(category);
        return ApiResponse.ok(category);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        articleCategoryMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

