package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_recruit_batch")
@EqualsAndHashCode(callSuper = true)
public class RecruitBatch extends BaseEntity {

    private String title;
    private String intro;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String contactName;
    private String contactAccount;
    private String qqGroup;
    private String publicNameMode;
}

