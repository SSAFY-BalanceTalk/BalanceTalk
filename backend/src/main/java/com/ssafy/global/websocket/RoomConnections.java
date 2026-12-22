package com.ssafy.global.websocket;

import com.ssafy.domain.room.service.RoomService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Component
public class RoomConnections {
    private record Membership(long userId, long roomId, long id) {}

    private static final class Presence {
        final Set<String> sessions = new HashSet<>();
        ScheduledFuture<?> timeout;
    }

    private final Map<String, Membership> bySession = new ConcurrentHashMap<>();
    private final Map<Membership, Presence> online = new ConcurrentHashMap<>();
    private final RoomService rooms;
    private final TaskScheduler scheduler;
    private final Duration grace;

    public RoomConnections(RoomService rooms, @Qualifier("roomScheduler") TaskScheduler scheduler,
                           @Value("${app.room.disconnect-grace:15s}") Duration grace) {
        this.rooms = rooms;
        this.scheduler = scheduler;
        this.grace = grace;
    }

    void register(String session, long userId, long roomId, long id) {
        Membership key = new Membership(userId, roomId, id);
        bySession.compute(session, (ignored, previous) -> {
            if (previous != null && !previous.equals(key)) detach(previous, session);
            online.compute(key, (member, current) -> {
                // 새 연결은 기존 예약과 다른 객체를 사용해 이미 실행 중인 이전 타이머도 무효화한다.
                if (current == null || current.sessions.isEmpty()) {
                    if (current != null && current.timeout != null) current.timeout.cancel(false);
                    current = new Presence();
                }
                current.sessions.add(session);
                return current;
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
        online.computeIfPresent(key, (member, current) -> {
            if (current.sessions.remove(session) && current.sessions.isEmpty()) {
                current.timeout = scheduler.schedule(() -> expire(key, current), Instant.now().plus(grace));
            }
            return current;
        });
    }

    private void expire(Membership key, Presence expected) {
        online.computeIfPresent(key, (member, current) -> {
            if (current != expected || !current.sessions.isEmpty()) return current;
            rooms.leaveIfDisconnected(member.userId(), member.roomId(), member.id());
            return null;
        });
    }
}
