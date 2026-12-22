package com.ssafy.domain.chat.service;

import com.ssafy.domain.chat.dto.ChatMessageRequest;
import com.ssafy.domain.chat.dto.ChatMessageResponse;
import java.util.List;

public interface ChatService {
    void send(long gameId, long userId, ChatMessageRequest request);
    List<ChatMessageResponse> history(long gameId, long userId);
}
