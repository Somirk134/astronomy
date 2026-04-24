package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.AuditRequest;
import com.tianwen.astronomy.entity.MessageBoard;
import com.tianwen.astronomy.mapper.MessageBoardMapper;
import com.tianwen.astronomy.util.SecurityUtils;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/messages")
@RequiredArgsConstructor
public class AdminMessageController {

    private final MessageBoardMapper messageBoardMapper;

    @GetMapping
    public ApiResponse<PageResponse<MessageBoard>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<MessageBoard> result = messageBoardMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<MessageBoard>()
                        .eq(StringUtils.hasText(status), MessageBoard::getStatus, status)
                        .and(StringUtils.hasText(keyword), wrapper -> wrapper
                                .like(MessageBoard::getNickname, keyword)
                                .or()
                                .like(MessageBoard::getContent, keyword))
                        .orderByDesc(MessageBoard::getCreatedAt));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @PutMapping("/{id}/approve")
    public ApiResponse<MessageBoard> approve(@PathVariable Long id, @RequestBody(required = false) AuditRequest request) {
        MessageBoard message = message(id);
        message.setStatus(AppConstants.STATUS_PUBLISHED);
        if (request != null && StringUtils.hasText(request.getRemark())) {
            message.setReplyContent(request.getRemark());
            message.setRepliedBy(SecurityUtils.currentAdminId());
            message.setRepliedAt(LocalDateTime.now());
        }
        messageBoardMapper.updateById(message);
        return ApiResponse.ok(message);
    }

    @PutMapping("/{id}/reject")
    public ApiResponse<MessageBoard> reject(@PathVariable Long id) {
        MessageBoard message = message(id);
        message.setStatus(AppConstants.STATUS_REJECTED);
        messageBoardMapper.updateById(message);
        return ApiResponse.ok(message);
    }

    @PutMapping("/{id}/reply")
    public ApiResponse<MessageBoard> reply(@PathVariable Long id, @RequestBody ReplyRequest request) {
        MessageBoard message = message(id);
        message.setStatus(AppConstants.STATUS_PUBLISHED);
        message.setReplyContent(request.getReplyContent());
        message.setRepliedBy(SecurityUtils.currentAdminId());
        message.setRepliedAt(LocalDateTime.now());
        messageBoardMapper.updateById(message);
        return ApiResponse.ok(message);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        messageBoardMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private MessageBoard message(Long id) {
        MessageBoard message = messageBoardMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("Message not found");
        }
        return message;
    }

    @Data
    public static class ReplyRequest {
        private String replyContent;
    }
}

