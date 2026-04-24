package com.tianwen.astronomy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MessageSubmitRequest {

    @NotBlank
    private String nickname;

    private String contact;
    private String messageType;

    @NotBlank
    private String content;
}

