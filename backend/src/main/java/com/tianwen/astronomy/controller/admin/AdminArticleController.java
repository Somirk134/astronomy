package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.Article;
import com.tianwen.astronomy.mapper.ArticleMapper;
import com.tianwen.astronomy.util.SecurityUtils;
import java.time.LocalDateTime;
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
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleMapper articleMapper;

    @GetMapping
    public ApiResponse<PageResponse<Article>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<Article> result = articleMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Article>()
                .eq(StringUtils.hasText(type), Article::getArticleType, type)
                .eq(StringUtils.hasText(status), Article::getStatus, status)
                .like(StringUtils.hasText(keyword), Article::getTitle, keyword)
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getUpdatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<Article> detail(@PathVariable Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException("Article not found");
        }
        return ApiResponse.ok(article);
    }

    @PostMapping
    public ApiResponse<Article> create(@RequestBody Article article) {
        article.setId(null);
        article.setCreatedBy(SecurityUtils.currentAdminId());
        article.setStatus(StringUtils.hasText(article.getStatus()) ? article.getStatus() : AppConstants.STATUS_DRAFT);
        article.setIsTop(article.getIsTop() == null ? 0 : article.getIsTop());
        article.setViewCount(0L);
        if (AppConstants.STATUS_PUBLISHED.equals(article.getStatus()) && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        articleMapper.insert(article);
        return ApiResponse.ok(article);
    }

    @PutMapping("/{id}")
    public ApiResponse<Article> update(@PathVariable Long id, @RequestBody Article article) {
        Article old = articleMapper.selectById(id);
        if (old == null) {
            throw new BusinessException("Article not found");
        }
        article.setId(id);
        if (AppConstants.STATUS_PUBLISHED.equals(article.getStatus()) && article.getPublishedAt() == null) {
            article.setPublishedAt(old.getPublishedAt() == null ? LocalDateTime.now() : old.getPublishedAt());
        }
        articleMapper.updateById(article);
        return ApiResponse.ok(articleMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        articleMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

