package com.tianwen.astronomy.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginResponse {

    private String token;
    private Long id;
    private String username;
    private String realName;
    private String roleCode;
    private AdminUserInfo adminInfo;
    private AdminUserInfo adminUser;

    public LoginResponse(String token, Long id, String username, String realName, String roleCode) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.roleCode = roleCode;
        this.adminInfo = new AdminUserInfo(id, username, realName, roleCode);
        this.adminUser = this.adminInfo;
    }

    @Data
    public static class AdminUserInfo {
        private final Long id;
        private final String username;
        private final String realName;
        private final String roleCode;
    }
}
