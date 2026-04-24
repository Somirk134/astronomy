package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_activity_photo")
@EqualsAndHashCode(callSuper = true)
public class ActivityPhoto extends BaseEntity {

    private Long albumId;
    private Long activityId;
    private String imageUrl;
    private String title;
    private String description;
    private String photographer;
    private Integer sortOrder;
}

