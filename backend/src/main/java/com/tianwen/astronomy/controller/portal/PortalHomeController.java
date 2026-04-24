package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.entity.Activity;
import com.tianwen.astronomy.entity.Article;
import com.tianwen.astronomy.entity.Banner;
import com.tianwen.astronomy.entity.Work;
import com.tianwen.astronomy.mapper.ActivityMapper;
import com.tianwen.astronomy.mapper.ArticleMapper;
import com.tianwen.astronomy.mapper.BannerMapper;
import com.tianwen.astronomy.mapper.WorkMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/home")
@RequiredArgsConstructor
public class PortalHomeController {

    private final BannerMapper bannerMapper;
    private final ArticleMapper articleMapper;
    private final ActivityMapper activityMapper;
    private final WorkMapper workMapper;

    @GetMapping
    public ApiResponse<Map<String, Object>> home() {
        List<Banner> banners = bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getPositionCode, "HOME")
                .eq(Banner::getStatus, AppConstants.STATUS_ENABLED)
                .orderByAsc(Banner::getSortOrder)
                .orderByDesc(Banner::getCreatedAt));
        List<Article> notices = articleMapper.selectPage(new Page<>(1, 6), new LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, AppConstants.STATUS_PUBLISHED)
                        .in(Article::getArticleType, "NEWS", "NOTICE", "ASTRO_INFO", "ANNOUNCEMENT")
                        .orderByDesc(Article::getIsTop)
                        .orderByDesc(Article::getPublishedAt)
                        .orderByDesc(Article::getCreatedAt))
                .getRecords();
        List<Activity> activities = activityMapper.selectPage(new Page<>(1, 6), publicActivityWrapper()
                        .orderByDesc(Activity::getActivityStart))
                .getRecords();
        List<Work> works = workMapper.selectPage(new Page<>(1, 8), new LambdaQueryWrapper<Work>()
                        .eq(Work::getStatus, AppConstants.STATUS_PUBLISHED)
                        .eq(Work::getIsRecommended, 1)
                        .orderByAsc(Work::getSortOrder)
                        .orderByDesc(Work::getCreatedAt))
                .getRecords();

        Map<String, Object> data = new HashMap<>();
        data.put("banners", banners);
        data.put("notices", notices);
        data.put("latestActivities", activities);
        data.put("featuredWorks", works);
        data.put("latestArticles", notices);
        data.put("upcomingActivities", activities);
        data.put("recommendedWorks", works);
        return ApiResponse.ok(data);
    }

    private LambdaQueryWrapper<Activity> publicActivityWrapper() {
        return new LambdaQueryWrapper<Activity>()
                .in(Activity::getStatus, "PUBLISHED", "SIGNUP_OPEN", "ONGOING", "ENDED");
    }
}
