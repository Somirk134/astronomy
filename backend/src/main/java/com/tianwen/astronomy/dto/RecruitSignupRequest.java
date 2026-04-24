package com.tianwen.astronomy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RecruitSignupRequest {

    private Long batchId;

    @NotBlank
    private String realName;

    private String grade;
    private String className;

    @NotBlank
    private String phone;

    private String contactAccount;
    private String targetDepartment;
    private String hasBasis;
    private String interestDirection;
    private String selfIntro;
    private Integer agreePublicName;
}

