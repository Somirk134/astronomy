package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_work_category")
@EqualsAndHashCode(callSuper = true)
public class WorkCategory extends BaseEntity {

    private String name;
    private Integer sortOrder;
}

