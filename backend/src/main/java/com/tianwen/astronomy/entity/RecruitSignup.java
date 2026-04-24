package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_recruit_signup")
@EqualsAndHashCode(callSuper = true)
public class RecruitSignup extends BaseEntity {

    private Long batchId;
    private String realName;
    private String grade;
    private String className;
    private String phone;
    private String contactAccount;
    private String targetDepartment;
    private String hasBasis;
    private String interestDirection;
    private String selfIntro;
    private Integer agreePublicName;
    private String status;
    private String auditRemark;
    private Long auditedBy;
    private LocalDateTime auditedAt;
}

