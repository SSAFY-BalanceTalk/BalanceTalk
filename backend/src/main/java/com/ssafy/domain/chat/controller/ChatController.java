package com.ssafy.domain.chat.controller;

import com.ssafy.domain.chat.dto.ChatMessageRequest;
import com.ssafy.domain.chat.dto.ChatMessageResponse;
import com.ssafy.domain.chat.service.ChatService;
import com.ssafy.domain.chat.service.ChatServiceImpl.Delivery;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chats;
    private final SimpMessagingTemplate broker;

    @GetMapping("/api/games/{gameId}/messages")
    public List<ChatMessageResponse> history(@PathVariable long gameId, @AuthenticationPrincipal Long userId) {
        return chats.history(gameId, userId);
    }

    @MessageMapping("/games/{gameId}/chat")
    public void send(@DestinationVariable("gameId") long gameId, Principal principal,
                     @Valid @Payload ChatMessageRequest request) {
        chats.send(gameId, Long.parseLong(principal.getName()), request);
    }

    @TransactionalEventListener
    public void deliver(Delivery delivery) {
        broker.convertAndSendToUser(Long.toString(delivery.sender()), "/queue/chat", delivery.message());
        if (delivery.opponent() != null) {
            broker.convertAndSendToUser(delivery.opponent().toString(), "/queue/chat", delivery.message());
        }
    }

    @MessageExceptionHandler
    @SendToUser(value = "/queue/chat-errors", broadcast = false)
    public String rejected(Exception error) {
        return "CHAT_REJECTED";
    }
}
