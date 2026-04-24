package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.dto.RecruitSignupRequest;
import com.tianwen.astronomy.entity.RecruitBatch;
import com.tianwen.astronomy.entity.RecruitSignup;
import com.tianwen.astronomy.mapper.RecruitSignupMapper;
import com.tianwen.astronomy.service.RecruitmentService;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/recruit")
@RequiredArgsConstructor
public class PortalRecruitController {

    private final RecruitmentService recruitmentService;
    private final RecruitSignupMapper recruitSignupMapper;

    @GetMapping("/active")
    public ApiResponse<Map<String, Object>> active() {
        RecruitBatch batch = recruitmentService.activeBatch();
        List<String> approvedNames = batch == null ? List.of() : approvedNames(batch);
        Map<String, Object> data = new HashMap<>();
        data.put("batch", batch);
        data.put("approvedNames", approvedNames);
        return ApiResponse.ok(data);
    }

    @PostMapping("/signup")
    public ApiResponse<RecruitSignup> signup(@Valid @RequestBody RecruitSignupRequest request) {
        return ApiResponse.ok(recruitmentService.signup(request));
    }

    private List<String> approvedNames(RecruitBatch batch) {
        if (AppConstants.PUBLIC_NAME_NONE.equals(batch.getPublicNameMode())) {
            return List.of();
        }
        return recruitSignupMapper.selectList(new LambdaQueryWrapper<RecruitSignup>()
                        .eq(RecruitSignup::getBatchId, batch.getId())
                        .eq(RecruitSignup::getStatus, AppConstants.STATUS_APPROVED)
                        .eq(RecruitSignup::getAgreePublicName, 1)
                        .orderByAsc(RecruitSignup::getCreatedAt))
                .stream()
                .map(RecruitSignup::getRealName)
                .map(name -> AppConstants.PUBLIC_NAME_MASKED.equals(batch.getPublicNameMode()) ? maskName(name) : name)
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

