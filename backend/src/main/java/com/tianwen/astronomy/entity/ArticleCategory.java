package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_article_category")
@EqualsAndHashCode(callSuper = true)
public class ArticleCategory extends BaseEntity {

    private String categoryType;
    private String name;
    private Integer sortOrder;
}

