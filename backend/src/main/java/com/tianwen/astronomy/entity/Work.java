package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_work")
@EqualsAndHashCode(callSuper = true)
public class Work extends BaseEntity {

    private Long categoryId;
    private String title;
    private String author;
    private String imageUrl;
    private String shootingTarget;
    private LocalDateTime shootingTime;
    private String shootingLocation;
    private String equipment;
    private String software;
    private String description;
    private String status;
    private Integer isRecommended;
    private Integer sortOrder;
}

