package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.dto.MessageSubmitRequest;
import com.tianwen.astronomy.entity.MessageBoard;
import com.tianwen.astronomy.mapper.MessageBoardMapper;
import com.tianwen.astronomy.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/messages")
@RequiredArgsConstructor
public class PortalMessageController {

    private final MessageBoardMapper messageBoardMapper;
    private final MessageService messageService;

    @GetMapping
    public ApiResponse<PageResponse<MessageBoard>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<MessageBoard> result = messageBoardMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<MessageBoard>()
                        .eq(MessageBoard::getStatus, AppConstants.STATUS_PUBLISHED)
                        .orderByDesc(MessageBoard::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @PostMapping
    public ApiResponse<MessageBoard> submit(@Valid @RequestBody MessageSubmitRequest request) {
        return ApiResponse.ok(messageService.submit(request));
    }
}

