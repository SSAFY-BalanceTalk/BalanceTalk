package com.ssafy.global.websocket;

import com.ssafy.domain.room.mapper.RoomMemberMapper;
import com.ssafy.global.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {
    private static final Pattern ROOM = Pattern.compile("/topic/rooms/([1-9][0-9]{0,18})");
    private static final Pattern CHAT = Pattern.compile("/app/games/[1-9][0-9]{0,18}/chat");
    private final JwtTokenProvider tokens;
    private final RoomConnections connections;
    private final RoomMemberMapper members;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (headers == null || headers.getCommand() == null) return message;
        switch (headers.getCommand()) {
            case CONNECT, STOMP -> authenticate(headers);
            case SUBSCRIBE -> authorize(headers);
            case SEND -> {
                if (headers.getUser() == null || headers.getDestination() == null
                        || !CHAT.matcher(headers.getDestination()).matches()) {
                    throw new AccessDeniedException("채팅 전송 권한이 없습니다.");
                }
            }
            case UNSUBSCRIBE, DISCONNECT -> { }
            // 방 상태 변경은 REST로만 처리한다. 클라이언트의 브로커 직접 발행은 허용하지 않는다.
            default -> throw new AccessDeniedException("지원하지 않는 요청입니다.");
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor headers) {
        String bearer = headers.getFirstNativeHeader("Authorization");
        headers.removeNativeHeader("Authorization");
        if (bearer == null || !bearer.startsWith("Bearer ") || !tokens.validateToken(bearer.substring(7))) {
            throw new AccessDeniedException("회원 인증이 필요합니다.");
        }
        Long id = tokens.getUserId(bearer.substring(7));
        headers.setUser(id::toString);
    }

    private void authorize(StompHeaderAccessor headers) {
        String destination = headers.getDestination();
        if (headers.getUser() == null || destination == null) {
            throw new AccessDeniedException("인증된 구독 요청이 필요합니다.");
        }
        if ("/topic/lobby".equals(destination) || "/user/queue/chat".equals(destination)
                || "/user/queue/chat-errors".equals(destination)) return;
        var match = ROOM.matcher(destination);
        if (match.matches()) {
            long roomId = Long.parseLong(match.group(1));
            long userId = Long.parseLong(headers.getUser().getName());
            Long membershipId = members.findMembershipId(roomId, userId);
            if (membershipId != null) {
                connections.register(headers.getSessionId(), userId, roomId, membershipId);
                return;
            }
        }
        throw new AccessDeniedException("구독 권한이 없습니다.");
    }
}
