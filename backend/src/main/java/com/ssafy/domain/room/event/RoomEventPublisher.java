package com.ssafy.domain.room.event;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class RoomEventPublisher {
    private final SimpMessagingTemplate broker;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(RoomChanged change) {
        broker.convertAndSend("/topic/rooms/" + change.roomId(), "ROOM_CHANGED");
        if (change.lobbyChanged()) {
            broker.convertAndSend("/topic/lobby", "LOBBY_CHANGED");
        }
    }
}
