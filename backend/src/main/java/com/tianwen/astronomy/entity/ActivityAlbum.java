package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_activity_album")
@EqualsAndHashCode(callSuper = true)
public class ActivityAlbum extends BaseEntity {

    private Long activityId;
    private String title;
    private String description;
    private String coverUrl;
    private Integer sortOrder;
}

