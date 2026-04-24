package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_site_config")
@EqualsAndHashCode(callSuper = true)
public class SiteConfig extends BaseEntity {

    private String configKey;
    private String configValue;
    private String description;
}
