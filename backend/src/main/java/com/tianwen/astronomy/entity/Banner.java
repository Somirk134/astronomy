package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_banner")
@EqualsAndHashCode(callSuper = true)
public class Banner extends BaseEntity {

    private String title;
    private String subtitle;
    private String imageUrl;
    private String linkUrl;
    private String positionCode;
    private Integer sortOrder;
    private String status;
}

