package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.AuditRequest;
import com.tianwen.astronomy.entity.Activity;
import com.tianwen.astronomy.entity.ActivitySignup;
import com.tianwen.astronomy.mapper.ActivityMapper;
import com.tianwen.astronomy.mapper.ActivitySignupMapper;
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
@RequestMapping("/api/admin/activities")
@RequiredArgsConstructor
public class AdminActivityController {

    private final ActivityMapper activityMapper;
    private final ActivitySignupMapper activitySignupMapper;

    @GetMapping
    public ApiResponse<PageResponse<Activity>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<Activity> result = activityMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Activity>()
                .eq(StringUtils.hasText(type), Activity::getActivityType, type)
                .eq(StringUtils.hasText(status), Activity::getStatus, status)
                .like(StringUtils.hasText(keyword), Activity::getTitle, keyword)
                .orderByDesc(Activity::getActivityStart)
                .orderByDesc(Activity::getUpdatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<Activity> detail(@PathVariable Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("Activity not found");
        }
        return ApiResponse.ok(activity);
    }

    @PostMapping
    public ApiResponse<Activity> create(@RequestBody Activity activity) {
        activity.setId(null);
        activity.setCreatedBy(SecurityUtils.currentAdminId());
        activity.setStatus(StringUtils.hasText(activity.getStatus()) ? activity.getStatus() : AppConstants.STATUS_DRAFT);
        activity.setSignupEnabled(activity.getSignupEnabled() == null ? 0 : activity.getSignupEnabled());
        activity.setPublicNameMode(activity.getPublicNameMode() == null ? AppConstants.PUBLIC_NAME_NONE : activity.getPublicNameMode());
        activity.setViewCount(0L);
        activityMapper.insert(activity);
        return ApiResponse.ok(activity);
    }

    @PutMapping("/{id}")
    public ApiResponse<Activity> update(@PathVariable Long id, @RequestBody Activity activity) {
        if (activityMapper.selectById(id) == null) {
            throw new BusinessException("Activity not found");
        }
        activity.setId(id);
        activityMapper.updateById(activity);
        return ApiResponse.ok(activityMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        activityMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/{id}/signups")
    public ApiResponse<PageResponse<ActivitySignup>> signups(
            @PathVariable Long id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size
    ) {
        Page<ActivitySignup> result = activitySignupMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ActivitySignup>()
                        .eq(ActivitySignup::getActivityId, id)
                        .eq(StringUtils.hasText(status), ActivitySignup::getStatus, status)
                        .and(StringUtils.hasText(keyword), wrapper -> wrapper
                                .like(ActivitySignup::getRealName, keyword)
                                .or()
                                .like(ActivitySignup::getPhone, keyword))
                        .orderByDesc(ActivitySignup::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @PutMapping("/signups/{signupId}/approve")
    public ApiResponse<ActivitySignup> approve(@PathVariable Long signupId, @RequestBody(required = false) AuditRequest request) {
        return ApiResponse.ok(audit(signupId, AppConstants.STATUS_APPROVED, request));
    }

    @PutMapping("/signups/{signupId}/reject")
    public ApiResponse<ActivitySignup> reject(@PathVariable Long signupId, @RequestBody(required = false) AuditRequest request) {
        return ApiResponse.ok(audit(signupId, AppConstants.STATUS_REJECTED, request));
    }

    private ActivitySignup audit(Long signupId, String status, AuditRequest request) {
        ActivitySignup signup = activitySignupMapper.selectById(signupId);
        if (signup == null) {
            throw new BusinessException("Activity signup not found");
        }
        signup.setStatus(status);
        signup.setAuditRemark(request == null ? null : request.getRemark());
        signup.setAuditedBy(SecurityUtils.currentAdminId());
        signup.setAuditedAt(LocalDateTime.now());
        activitySignupMapper.updateById(signup);
        return signup;
    }
}

