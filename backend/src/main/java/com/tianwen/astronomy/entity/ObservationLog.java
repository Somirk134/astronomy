package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_observation_log")
@EqualsAndHashCode(callSuper = true)
public class ObservationLog extends BaseEntity {

    private Long activityId;
    private String title;
    private LocalDateTime observationTime;
    private String location;
    private String weather;
    private String seeing;
    private String targets;
    private String equipment;
    private String recordContent;
    private String coverUrl;
    private String status;
}

