package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.entity.Activity;
import com.tianwen.astronomy.entity.ActivitySignup;
import com.tianwen.astronomy.entity.Article;
import com.tianwen.astronomy.entity.MessageBoard;
import com.tianwen.astronomy.entity.RecruitSignup;
import com.tianwen.astronomy.entity.Work;
import com.tianwen.astronomy.mapper.ActivityMapper;
import com.tianwen.astronomy.mapper.ActivitySignupMapper;
import com.tianwen.astronomy.mapper.ArticleMapper;
import com.tianwen.astronomy.mapper.MessageBoardMapper;
import com.tianwen.astronomy.mapper.RecruitSignupMapper;
import com.tianwen.astronomy.mapper.ResourceFileMapper;
import com.tianwen.astronomy.mapper.WorkMapper;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final ArticleMapper articleMapper;
    private final ActivityMapper activityMapper;
    private final ActivitySignupMapper activitySignupMapper;
    private final RecruitSignupMapper recruitSignupMapper;
    private final WorkMapper workMapper;
    private final ResourceFileMapper resourceFileMapper;
    private final MessageBoardMapper messageBoardMapper;

    @GetMapping
    public ApiResponse<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        Long publishedArticles = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, AppConstants.STATUS_PUBLISHED));
        Long activities = activityMapper.selectCount(new LambdaQueryWrapper<Activity>()
                .ne(Activity::getStatus, AppConstants.STATUS_DRAFT));
        Long publishedWorks = workMapper.selectCount(new LambdaQueryWrapper<Work>()
                .eq(Work::getStatus, AppConstants.STATUS_PUBLISHED));
        Long totalMessages = messageBoardMapper.selectCount(new LambdaQueryWrapper<MessageBoard>());
        data.put("publishedArticles", publishedArticles);
        data.put("activities", activities);
        data.put("publishedWorks", publishedWorks);
        data.put("totalArticles", publishedArticles);
        data.put("totalActivities", activities);
        data.put("totalWorks", publishedWorks);
        data.put("totalMessages", totalMessages);
        data.put("totalResources", resourceFileMapper.selectCount(new LambdaQueryWrapper<>()));
        data.put("pendingActivitySignups", activitySignupMapper.selectCount(new LambdaQueryWrapper<ActivitySignup>()
                .eq(ActivitySignup::getStatus, AppConstants.STATUS_PENDING)));
        data.put("pendingRecruitSignups", recruitSignupMapper.selectCount(new LambdaQueryWrapper<RecruitSignup>()
                .eq(RecruitSignup::getStatus, AppConstants.STATUS_PENDING)));
        data.put("pendingMessages", messageBoardMapper.selectCount(new LambdaQueryWrapper<MessageBoard>()
                .eq(MessageBoard::getStatus, AppConstants.STATUS_PENDING)));
        return ApiResponse.ok(data);
    }
}
