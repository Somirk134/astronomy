package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.AuditRequest;
import com.tianwen.astronomy.entity.RecruitBatch;
import com.tianwen.astronomy.entity.RecruitSignup;
import com.tianwen.astronomy.mapper.RecruitBatchMapper;
import com.tianwen.astronomy.mapper.RecruitSignupMapper;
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
@RequestMapping("/api/admin/recruit")
@RequiredArgsConstructor
public class AdminRecruitController {

    private final RecruitBatchMapper recruitBatchMapper;
    private final RecruitSignupMapper recruitSignupMapper;

    @GetMapping("/batches")
    public ApiResponse<PageResponse<RecruitBatch>> batches(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<RecruitBatch> result = recruitBatchMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<RecruitBatch>()
                        .eq(StringUtils.hasText(status), RecruitBatch::getStatus, status)
                        .like(StringUtils.hasText(keyword), RecruitBatch::getTitle, keyword)
                        .orderByDesc(RecruitBatch::getStartTime));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/batches/{id}")
    public ApiResponse<RecruitBatch> batchDetail(@PathVariable Long id) {
        RecruitBatch batch = recruitBatchMapper.selectById(id);
        if (batch == null) {
            throw new BusinessException("Recruit batch not found");
        }
        return ApiResponse.ok(batch);
    }

    @PostMapping("/batches")
    public ApiResponse<RecruitBatch> createBatch(@RequestBody RecruitBatch batch) {
        batch.setId(null);
        batch.setStatus(StringUtils.hasText(batch.getStatus()) ? batch.getStatus() : AppConstants.STATUS_DRAFT);
        batch.setPublicNameMode(batch.getPublicNameMode() == null ? AppConstants.PUBLIC_NAME_NONE : batch.getPublicNameMode());
        recruitBatchMapper.insert(batch);
        return ApiResponse.ok(batch);
    }

    @PutMapping("/batches/{id}")
    public ApiResponse<RecruitBatch> updateBatch(@PathVariable Long id, @RequestBody RecruitBatch batch) {
        if (recruitBatchMapper.selectById(id) == null) {
            throw new BusinessException("Recruit batch not found");
        }
        batch.setId(id);
        recruitBatchMapper.updateById(batch);
        return ApiResponse.ok(recruitBatchMapper.selectById(id));
    }

    @DeleteMapping("/batches/{id}")
    public ApiResponse<Void> deleteBatch(@PathVariable Long id) {
        recruitBatchMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/signups")
    public ApiResponse<PageResponse<RecruitSignup>> signups(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size
    ) {
        Page<RecruitSignup> result = recruitSignupMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<RecruitSignup>()
                        .eq(batchId != null, RecruitSignup::getBatchId, batchId)
                        .eq(StringUtils.hasText(status), RecruitSignup::getStatus, status)
                        .and(StringUtils.hasText(keyword), wrapper -> wrapper
                                .like(RecruitSignup::getRealName, keyword)
                                .or()
                                .like(RecruitSignup::getPhone, keyword))
                        .orderByDesc(RecruitSignup::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @PutMapping("/signups/{signupId}/approve")
    public ApiResponse<RecruitSignup> approve(@PathVariable Long signupId, @RequestBody(required = false) AuditRequest request) {
        return ApiResponse.ok(audit(signupId, AppConstants.STATUS_APPROVED, request));
    }

    @PutMapping("/signups/{signupId}/reject")
    public ApiResponse<RecruitSignup> reject(@PathVariable Long signupId, @RequestBody(required = false) AuditRequest request) {
        return ApiResponse.ok(audit(signupId, AppConstants.STATUS_REJECTED, request));
    }

    private RecruitSignup audit(Long signupId, String status, AuditRequest request) {
        RecruitSignup signup = recruitSignupMapper.selectById(signupId);
        if (signup == null) {
            throw new BusinessException("Recruit signup not found");
        }
        signup.setStatus(status);
        signup.setAuditRemark(request == null ? null : request.getRemark());
        signup.setAuditedBy(SecurityUtils.currentAdminId());
        signup.setAuditedAt(LocalDateTime.now());
        recruitSignupMapper.updateById(signup);
        return signup;
    }
}

