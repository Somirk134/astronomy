package com.tianwen.astronomy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActivitySignupRequest {

    @NotBlank
    private String realName;

    private String schoolNo;
    private String grade;
    private String className;

    @NotBlank
    private String phone;

    private String contactAccount;
    private String reason;
    private String remark;
    private Integer agreePublicName;
}

