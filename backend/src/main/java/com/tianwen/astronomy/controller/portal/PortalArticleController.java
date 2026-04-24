package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.Article;
import com.tianwen.astronomy.entity.ArticleCategory;
import com.tianwen.astronomy.mapper.ArticleCategoryMapper;
import com.tianwen.astronomy.mapper.ArticleMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/articles")
@RequiredArgsConstructor
public class PortalArticleController {

    private final ArticleMapper articleMapper;
    private final ArticleCategoryMapper articleCategoryMapper;

    @GetMapping("/categories")
    public ApiResponse<List<ArticleCategory>> categories(@RequestParam(required = false) String type) {
        return ApiResponse.ok(articleCategoryMapper.selectList(new LambdaQueryWrapper<ArticleCategory>()
                .eq(StringUtils.hasText(type), ArticleCategory::getCategoryType, type)
                .orderByAsc(ArticleCategory::getSortOrder)
                .orderByAsc(ArticleCategory::getId)));
    }

    @GetMapping
    public ApiResponse<PageResponse<Article>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<Article> result = articleMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, AppConstants.STATUS_PUBLISHED)
                .eq(StringUtils.hasText(type), Article::getArticleType, type)
                .eq(categoryId != null, Article::getCategoryId, categoryId)
                .like(StringUtils.hasText(keyword), Article::getTitle, keyword)
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getPublishedAt)
                .orderByDesc(Article::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<Article> detail(@PathVariable Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || !AppConstants.STATUS_PUBLISHED.equals(article.getStatus())) {
            throw new BusinessException("Article not found");
        }
        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, id)
                .setSql("view_count = view_count + 1"));
        article.setViewCount(article.getViewCount() == null ? 1 : article.getViewCount() + 1);
        return ApiResponse.ok(article);
    }
}

