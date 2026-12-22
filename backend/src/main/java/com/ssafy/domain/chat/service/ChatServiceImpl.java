package com.ssafy.domain.chat.service;

import com.ssafy.domain.chat.dto.ChatMessageRequest;
import com.ssafy.domain.chat.dto.ChatMessageResponse;
import com.ssafy.domain.chat.mapper.ChatMapper;
import com.ssafy.domain.room.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    private final ChatMapper chats;
    private final RoomMapper rooms;
    private final ApplicationEventPublisher events;

    public record Delivery(long sender, Long opponent, ChatMessageResponse message) {}

    private long requirePlayer(long gameId, long userId) {
        Long roomId = chats.room(gameId, userId);
        if (roomId == null) throw new ResponseStatusException(NOT_FOUND);
        return roomId;
    }

    @Override
    public List<ChatMessageResponse> history(long gameId, long userId) {
        requirePlayer(gameId, userId);
        return chats.history(gameId);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void send(long gameId, long userId, ChatMessageRequest request) {
        long roomId = requirePlayer(gameId, userId);
        if (!"PLAYING".equals(rooms.lockActiveRoomStatus(roomId))) throw new ResponseStatusException(CONFLICT);
        String key = request.clientMessageId().toString();
        String content = request.content().strip();
        var previous = chats.find(gameId, userId, key);
        if (previous != null) {
            if (!previous.content().equals(content)) throw new ResponseStatusException(CONFLICT);
            // 재전송은 발신자에게만 기존 저장 결과를 돌려준다.
            events.publishEvent(new Delivery(userId, null, previous));
            return;
        }
        if (chats.insert(gameId, userId, key, content) != 1) throw new ResponseStatusException(CONFLICT);
        events.publishEvent(new Delivery(userId, chats.opponent(gameId, userId), chats.find(gameId, userId, key)));
    }
}
