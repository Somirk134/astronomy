package com.tianwen.astronomy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.RecruitSignupRequest;
import com.tianwen.astronomy.entity.RecruitBatch;
import com.tianwen.astronomy.entity.RecruitSignup;
import com.tianwen.astronomy.mapper.RecruitBatchMapper;
import com.tianwen.astronomy.mapper.RecruitSignupMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecruitmentService {

    private final RecruitBatchMapper recruitBatchMapper;
    private final RecruitSignupMapper recruitSignupMapper;

    public RecruitBatch activeBatch() {
        LocalDateTime now = LocalDateTime.now();
        return recruitBatchMapper.selectList(new LambdaQueryWrapper<RecruitBatch>()
                        .eq(RecruitBatch::getStatus, AppConstants.STATUS_PUBLISHED)
                        .le(RecruitBatch::getStartTime, now)
                        .ge(RecruitBatch::getEndTime, now)
                        .orderByDesc(RecruitBatch::getStartTime))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public RecruitSignup signup(RecruitSignupRequest request) {
        RecruitBatch batch = request.getBatchId() == null
                ? activeBatch()
                : recruitBatchMapper.selectById(request.getBatchId());
        if (batch == null) {
            throw new BusinessException("Recruit batch not found");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!AppConstants.STATUS_PUBLISHED.equals(batch.getStatus())
                || now.isBefore(batch.getStartTime())
                || now.isAfter(batch.getEndTime())) {
            throw new BusinessException("Recruit signup is not open");
        }
        Long duplicate = recruitSignupMapper.selectCount(new LambdaQueryWrapper<RecruitSignup>()
                .eq(RecruitSignup::getBatchId, batch.getId())
                .eq(RecruitSignup::getPhone, request.getPhone()));
        if (duplicate > 0) {
            throw new BusinessException("This phone number has already submitted a recruit signup");
        }

        RecruitSignup signup = new RecruitSignup();
        signup.setBatchId(batch.getId());
        signup.setRealName(request.getRealName());
        signup.setGrade(request.getGrade());
        signup.setClassName(request.getClassName());
        signup.setPhone(request.getPhone());
        signup.setContactAccount(request.getContactAccount());
        signup.setTargetDepartment(request.getTargetDepartment());
        signup.setHasBasis(request.getHasBasis());
        signup.setInterestDirection(request.getInterestDirection());
        signup.setSelfIntro(request.getSelfIntro());
        signup.setAgreePublicName(request.getAgreePublicName() == null ? 0 : request.getAgreePublicName());
        signup.setStatus(AppConstants.STATUS_PENDING);
        recruitSignupMapper.insert(signup);
        return signup;
    }
}

