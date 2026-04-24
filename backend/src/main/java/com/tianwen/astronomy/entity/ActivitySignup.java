package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_activity_signup")
@EqualsAndHashCode(callSuper = true)
public class ActivitySignup extends BaseEntity {

    private Long activityId;
    private String realName;
    private String schoolNo;
    private String grade;
    private String className;
    private String phone;
    private String contactAccount;
    private String reason;
    private String remark;
    private Integer agreePublicName;
    private String status;
    private String auditRemark;
    private Long auditedBy;
    private LocalDateTime auditedAt;
}

