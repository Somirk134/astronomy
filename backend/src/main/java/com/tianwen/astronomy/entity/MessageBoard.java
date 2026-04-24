package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_message_board")
@EqualsAndHashCode(callSuper = true)
public class MessageBoard extends BaseEntity {

    private String nickname;
    private String contact;
    private String messageType;
    private String content;
    private String status;
    private String replyContent;
    private Long repliedBy;
    private LocalDateTime repliedAt;
}

