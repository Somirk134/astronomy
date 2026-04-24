package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_resource_category")
@EqualsAndHashCode(callSuper = true)
public class ResourceCategory extends BaseEntity {

    private String name;
    private Integer sortOrder;
}

