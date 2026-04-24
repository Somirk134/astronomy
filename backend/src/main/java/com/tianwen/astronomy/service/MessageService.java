package com.tianwen.astronomy.service;

import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.dto.MessageSubmitRequest;
import com.tianwen.astronomy.entity.MessageBoard;
import com.tianwen.astronomy.mapper.MessageBoardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageBoardMapper messageBoardMapper;

    public MessageBoard submit(MessageSubmitRequest request) {
        MessageBoard message = new MessageBoard();
        message.setNickname(request.getNickname());
        message.setContact(request.getContact());
        message.setMessageType(request.getMessageType() == null ? "QUESTION" : request.getMessageType());
        message.setContent(request.getContent());
        message.setStatus(AppConstants.STATUS_PENDING);
        messageBoardMapper.insert(message);
        return message;
    }
}

