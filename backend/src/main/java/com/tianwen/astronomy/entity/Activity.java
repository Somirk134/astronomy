package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_activity")
@EqualsAndHashCode(callSuper = true)
public class Activity extends BaseEntity {

    private String title;
    private String activityType;
    private String coverUrl;
    private String summary;
    private String content;
    private String location;
    private LocalDateTime activityStart;
    private LocalDateTime activityEnd;
    private LocalDateTime signupStart;
    private LocalDateTime signupEnd;
    private Integer capacity;
    private String status;
    private Integer signupEnabled;
    private String publicNameMode;
    private Long viewCount;
    private Long createdBy;
}

