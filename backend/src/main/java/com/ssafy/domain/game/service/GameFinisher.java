package com.ssafy.domain.game.service;

import com.ssafy.domain.game.mapper.GameMapper;
import com.ssafy.domain.game.mapper.GameReviewMapper;
import com.ssafy.domain.room.event.RoomChanged;
import com.ssafy.domain.room.mapper.RoomMapper;
import com.ssafy.domain.room.mapper.RoomMemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.LongFunction;

/** 판정이 끝난 경기를 종료하고 방을 대기 상태로 되돌린다. 재대결은 기존 준비·시작 기능을 그대로 쓴다. */
@Component
@RequiredArgsConstructor
public class GameFinisher {
    private final GameReviewMapper reviews;
    private final GameMapper games;
    private final RoomMapper rooms;
    private final RoomMemberMapper members;
    private final ApplicationEventPublisher events;

    /** 판정 완료. 이미 무효가 됐거나 끝난 경기면 false */
    @Transactional
    public boolean finish(long gameId) {
        return end(gameId, reviews::finish);
    }

    /** 판정 실패. 진행 중이거나 완료된 판정이 있으면 false */
    @Transactional
    public boolean fail(long gameId) {
        return end(gameId, reviews::fail);
    }

    /** 판정 도중 멈춘 경기의 시간 초과 */
    @Transactional
    public boolean timeout(long gameId) {
        return end(gameId, reviews::timeout);
    }

    private boolean end(long gameId, LongFunction<Integer> update) {
        // 퇴장 처리와 같은 방 → 경기 순으로 잠가 교착을 막는다.
        long roomId = reviews.roomId(gameId);
        rooms.lockActiveRoomStatus(roomId);
        if (update.apply(gameId) != 1) return false;
        games.setRoomStatus(roomId, "WAITING");
        members.resetReady(roomId);
        events.publishEvent(new RoomChanged(roomId, true));
        return true;
    }
}
