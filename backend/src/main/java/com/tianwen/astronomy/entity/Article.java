package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_article")
@EqualsAndHashCode(callSuper = true)
public class Article extends BaseEntity {

    private String articleType;
    private Long categoryId;
    private String title;
    private String summary;
    private String coverUrl;
    private String content;
    private String author;
    private String source;
    private String status;
    private Integer isTop;
    private Long viewCount;
    private LocalDateTime publishedAt;
    private Long createdBy;
}

