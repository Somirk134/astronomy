package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_file_info")
@EqualsAndHashCode(callSuper = true)
public class FileInfo extends BaseEntity {

    private String originalName;
    private String storedName;
    private String fileUrl;
    private String filePath;
    private Long fileSize;
    private String contentType;
    private String bizType;
    private Long uploadedBy;
}

