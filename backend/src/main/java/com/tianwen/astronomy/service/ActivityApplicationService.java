package com.tianwen.astronomy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.ActivitySignupRequest;
import com.tianwen.astronomy.entity.Activity;
import com.tianwen.astronomy.entity.ActivitySignup;
import com.tianwen.astronomy.mapper.ActivityMapper;
import com.tianwen.astronomy.mapper.ActivitySignupMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ActivityApplicationService {

    private static final List<String> OPEN_STATUSES = List.of("PUBLISHED", "SIGNUP_OPEN", "ONGOING");

    private final ActivityMapper activityMapper;
    private final ActivitySignupMapper activitySignupMapper;

    public ActivitySignup signup(Long activityId, ActivitySignupRequest request) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("Activity not found");
        }
        if (!Integer.valueOf(1).equals(activity.getSignupEnabled())) {
            throw new BusinessException("Activity signup is not enabled");
        }
        if (!OPEN_STATUSES.contains(activity.getStatus())) {
            throw new BusinessException("Activity is not open for signup");
        }
        LocalDateTime now = LocalDateTime.now();
        if (activity.getSignupStart() != null && now.isBefore(activity.getSignupStart())) {
            throw new BusinessException("Activity signup has not started");
        }
        if (activity.getSignupEnd() != null && now.isAfter(activity.getSignupEnd())) {
            throw new BusinessException("Activity signup has ended");
        }
        if (StringUtils.hasText(request.getPhone())) {
            Long duplicate = activitySignupMapper.selectCount(new LambdaQueryWrapper<ActivitySignup>()
                    .eq(ActivitySignup::getActivityId, activityId)
                    .eq(ActivitySignup::getPhone, request.getPhone()));
            if (duplicate > 0) {
                throw new BusinessException("This phone number has already signed up for the activity");
            }
        }
        if (activity.getCapacity() != null && activity.getCapacity() > 0) {
            Long occupied = activitySignupMapper.selectCount(new LambdaQueryWrapper<ActivitySignup>()
                    .eq(ActivitySignup::getActivityId, activityId)
                    .in(ActivitySignup::getStatus, AppConstants.STATUS_PENDING, AppConstants.STATUS_APPROVED));
            if (occupied >= activity.getCapacity()) {
                throw new BusinessException("Activity capacity is full");
            }
        }

        ActivitySignup signup = new ActivitySignup();
        signup.setActivityId(activityId);
        signup.setRealName(request.getRealName());
        signup.setSchoolNo(request.getSchoolNo());
        signup.setGrade(request.getGrade());
        signup.setClassName(request.getClassName());
        signup.setPhone(request.getPhone());
        signup.setContactAccount(request.getContactAccount());
        signup.setReason(request.getReason());
        signup.setRemark(request.getRemark());
        signup.setAgreePublicName(request.getAgreePublicName() == null ? 0 : request.getAgreePublicName());
        signup.setStatus(AppConstants.STATUS_PENDING);
        activitySignupMapper.insert(signup);
        return signup;
    }
}

