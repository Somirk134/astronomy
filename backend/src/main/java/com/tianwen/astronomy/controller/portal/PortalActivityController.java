package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.ActivitySignupRequest;
import com.tianwen.astronomy.entity.Activity;
import com.tianwen.astronomy.entity.ActivityAlbum;
import com.tianwen.astronomy.entity.ActivityPhoto;
import com.tianwen.astronomy.entity.ActivitySignup;
import com.tianwen.astronomy.mapper.ActivityAlbumMapper;
import com.tianwen.astronomy.mapper.ActivityMapper;
import com.tianwen.astronomy.mapper.ActivityPhotoMapper;
import com.tianwen.astronomy.mapper.ActivitySignupMapper;
import com.tianwen.astronomy.service.ActivityApplicationService;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/activities")
@RequiredArgsConstructor
public class PortalActivityController {

    private final ActivityMapper activityMapper;
    private final ActivitySignupMapper activitySignupMapper;
    private final ActivityAlbumMapper activityAlbumMapper;
    private final ActivityPhotoMapper activityPhotoMapper;
    private final ActivityApplicationService activityApplicationService;

    @GetMapping
    public ApiResponse<PageResponse<Activity>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<Activity> result = activityMapper.selectPage(new Page<>(page, size), publicWrapper()
                .eq(StringUtils.hasText(type), Activity::getActivityType, type)
                .like(StringUtils.hasText(keyword), Activity::getTitle, keyword)
                .orderByDesc(Activity::getActivityStart));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null || !isPublic(activity)) {
            throw new BusinessException("Activity not found");
        }
        activityMapper.update(null, new LambdaUpdateWrapper<Activity>()
                .eq(Activity::getId, id)
                .setSql("view_count = view_count + 1"));
        List<String> approvedNames = approvedNames(activity);
        Long approvedCount = activitySignupMapper.selectCount(new LambdaQueryWrapper<ActivitySignup>()
                .eq(ActivitySignup::getActivityId, id)
                .eq(ActivitySignup::getStatus, AppConstants.STATUS_APPROVED));
        List<ActivityAlbum> albums = activityAlbumMapper.selectList(new LambdaQueryWrapper<ActivityAlbum>()
                .eq(ActivityAlbum::getActivityId, id)
                .orderByAsc(ActivityAlbum::getSortOrder)
                .orderByDesc(ActivityAlbum::getCreatedAt));

        Map<Long, List<ActivityPhoto>> photosByAlbum = new HashMap<>();
        for (ActivityAlbum album : albums) {
            photosByAlbum.put(album.getId(), activityPhotoMapper.selectList(new LambdaQueryWrapper<ActivityPhoto>()
                    .eq(ActivityPhoto::getAlbumId, album.getId())
                    .orderByAsc(ActivityPhoto::getSortOrder)
                    .orderByAsc(ActivityPhoto::getId)));
        }

        Map<String, Object> data = new HashMap<>();
        data.put("activity", activity);
        data.put("approvedCount", approvedCount);
        data.put("approvedNames", approvedNames);
        data.put("albums", albums);
        data.put("photosByAlbum", photosByAlbum);
        return ApiResponse.ok(data);
    }

    @PostMapping("/{id}/signup")
    public ApiResponse<ActivitySignup> signup(
            @PathVariable Long id,
            @Valid @RequestBody ActivitySignupRequest request
    ) {
        return ApiResponse.ok(activityApplicationService.signup(id, request));
    }

    private LambdaQueryWrapper<Activity> publicWrapper() {
        return new LambdaQueryWrapper<Activity>()
                .in(Activity::getStatus, "PUBLISHED", "SIGNUP_OPEN", "ONGOING", "ENDED");
    }

    private boolean isPublic(Activity activity) {
        return List.of("PUBLISHED", "SIGNUP_OPEN", "ONGOING", "ENDED").contains(activity.getStatus());
    }

    private List<String> approvedNames(Activity activity) {
        if (AppConstants.PUBLIC_NAME_NONE.equals(activity.getPublicNameMode())) {
            return List.of();
        }
        return activitySignupMapper.selectList(new LambdaQueryWrapper<ActivitySignup>()
                        .eq(ActivitySignup::getActivityId, activity.getId())
                        .eq(ActivitySignup::getStatus, AppConstants.STATUS_APPROVED)
                        .eq(ActivitySignup::getAgreePublicName, 1)
                        .orderByAsc(ActivitySignup::getCreatedAt))
                .stream()
                .map(ActivitySignup::getRealName)
                .map(name -> AppConstants.PUBLIC_NAME_MASKED.equals(activity.getPublicNameMode()) ? maskName(name) : name)
                .toList();
    }

    private String maskName(String name) {
        if (!StringUtils.hasText(name)) {
            return "";
        }
        if (name.length() <= 1) {
            return name;
        }
        return name.substring(0, 1) + "**";
    }
}

