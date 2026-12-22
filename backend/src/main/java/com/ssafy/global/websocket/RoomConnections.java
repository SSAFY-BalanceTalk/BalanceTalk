package com.ssafy.global.websocket;

import com.ssafy.domain.room.service.RoomService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RoomConnections {
    private record Membership(long userId, long roomId, long id) {}

    private final Map<String, Membership> bySession = new ConcurrentHashMap<>();
    private final Map<Membership, Set<String>> online = new ConcurrentHashMap<>();
    private final RoomService rooms;

    public RoomConnections(RoomService rooms) {
        this.rooms = rooms;
    }

    void register(String session, long userId, long roomId, long id) {
        Membership key = new Membership(userId, roomId, id);
        bySession.compute(session, (ignored, previous) -> {
            if (previous != null && !previous.equals(key)) detach(previous, session);
            online.compute(key, (member, sessions) -> {
                if (sessions == null) sessions = new HashSet<>();
                sessions.add(session);
                return sessions;
            });
            return key;
        });
    }

    @EventListener
    public void disconnected(SessionDisconnectEvent event) {
        bySession.computeIfPresent(event.getSessionId(), (session, key) -> {
            detach(key, session);
            return null;
        });
    }

    private void detach(Membership key, String session) {
        online.computeIfPresent(key, (member, sessions) -> {
            if (!sessions.remove(session) || !sessions.isEmpty()) return sessions;
            rooms.leaveIfDisconnected(member.userId(), member.roomId(), member.id());
            return null;
        });
    }
}
