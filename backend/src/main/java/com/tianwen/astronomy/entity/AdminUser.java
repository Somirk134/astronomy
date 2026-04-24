package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_admin_user")
@EqualsAndHashCode(callSuper = true)
public class AdminUser extends BaseEntity {

    private String username;
    private String passwordHash;
    private String realName;
    private String avatarUrl;
    private String phone;
    private String email;
    private String roleCode;
    private String status;
    private LocalDateTime lastLoginAt;
}

