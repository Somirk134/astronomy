package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_resource_file")
@EqualsAndHashCode(callSuper = true)
public class ResourceFile extends BaseEntity {

    private Long categoryId;
    private String title;
    private String description;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private Long downloadCount;
    private String status;
    private Integer sortOrder;
}

