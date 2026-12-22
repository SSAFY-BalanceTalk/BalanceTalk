package com.ssafy.domain.game.service;

import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.mapper.GameMapper;
import com.ssafy.domain.game.model.Game;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.game.model.StageTimer;
import com.ssafy.domain.room.event.RoomChanged;
import com.ssafy.domain.room.mapper.RoomMapper;
import com.ssafy.domain.room.mapper.RoomMemberMapper;
import com.ssafy.domain.room.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Instant;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameMapper games;
    private final RoomMapper rooms;
    private final RoomMemberMapper members;
    private final RoomService roomService;
    private final ApplicationEventPublisher events;
    private final SecureRandom random = new SecureRandom();

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public GameResponse start(long roomId, long userId) {
        String status = rooms.lockActiveRoomStatus(roomId);
        if (status == null) throw new ResponseStatusException(NOT_FOUND);
        if (!"WAITING".equals(status)) throw new ResponseStatusException(CONFLICT);
        var players = members.findMembers(roomId);
        if (players.stream().noneMatch(p -> p.host() && p.userId() == userId)) {
            throw new ResponseStatusException(FORBIDDEN);
        }
        if (players.size() != 2 || players.stream().anyMatch(p -> !p.ready())) {
            throw new ResponseStatusException(CONFLICT, "두 참가자 모두 준비해야 합니다.");
        }

        var game = new Game();
        game.setRoomId(roomId);
        game.setStage(GameStage.OPENING);
        game.setEndsAt(games.serverTime().plusSeconds(rooms.findSettings(roomId).openingSeconds()));
        if (games.insert(game) != 1) {
            throw new ResponseStatusException(CONFLICT, "사용 가능한 주제가 없습니다.");
        }
        int a = random.nextInt(2);
        games.addPlayers(game.getId(), players.get(a).userId(), players.get(1 - a).userId());
        games.setRoomStatus(roomId, "PLAYING");
        events.publishEvent(new RoomChanged(roomId, true));
        return current(roomId, userId);
    }

    @Override
    public GameResponse current(long roomId, long userId) {
        var game = games.current(roomId, userId);
        if (game == null) throw new ResponseStatusException(NOT_FOUND);
        return game;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public GameResponse vote(long roomId, long gameId, long userId, GameStage stage, boolean agreed) {
        // 같은 방의 동의·취소·퇴장을 직렬화하고 이전 단계의 지연 요청을 차단한다.
        if (!"PLAYING".equals(rooms.lockActiveRoomStatus(roomId))) {
            throw new ResponseStatusException(CONFLICT);
        }
        var game = current(roomId, userId);
        if (game.gameId() != gameId || game.stage() != stage || !"PLAYING".equals(game.status())) {
            throw new ResponseStatusException(CONFLICT);
        }
        var timer = games.timer(roomId);
        if (timer.expired()) {
            advance(timer, timer.endsAt());
        } else if (game.mySkip() == agreed) {
            return game;
        } else if (agreed && game.opponentSkip()) {
            advance(timer, timer.serverTime());
        } else {
            games.vote(gameId, userId, agreed);
        }
        events.publishEvent(new RoomChanged(roomId, false));
        return current(roomId, userId);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void expire(long roomId) {
        // 후보 조회 후 동의나 퇴장이 먼저 처리됐을 수 있으므로 잠금 후 다시 확인한다.
        if (!"PLAYING".equals(rooms.lockActiveRoomStatus(roomId))) return;
        var timer = games.timer(roomId);
        if (timer == null || !timer.expired()) return;
        advance(timer, timer.endsAt());
        events.publishEvent(new RoomChanged(roomId, false));
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void completeArguments(long roomId, long gameId, GameStage stage) {
        var timer = games.timer(roomId);
        if (timer == null || timer.gameId() != gameId || timer.stage() != stage) {
            throw new ResponseStatusException(CONFLICT);
        }
        advance(timer, timer.expired() ? timer.endsAt() : timer.serverTime());
    }

    private void advance(StageTimer timer, Instant boundary) {
        // 서버 중단 중 여러 단계가 끝났다면 현재 유효한 단계까지 한 번에 복구한다.
        GameStage stage = timer.stage();
        String status = "PLAYING";
        do {
            switch (stage) {
                case OPENING -> {
                    stage = GameStage.FREE_DEBATE;
                    boundary = boundary.plusSeconds(timer.debateSeconds());
                }
                case FREE_DEBATE -> {
                    stage = GameStage.CLOSING;
                    boundary = boundary.plusSeconds(timer.closingSeconds());
                }
                case CLOSING -> status = "JUDGING";
            }
        } while ("PLAYING".equals(status) && !boundary.isAfter(timer.serverTime()));
        games.advance(timer.gameId(), stage, status, boundary);
        games.resetVotes(timer.gameId());
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void leave(long roomId, long gameId, long userId) {
        // 대기방 퇴장과 동일한 순서로 잠그고, 이전 경기의 요청은 거절한다.
        members.lockUser(userId);
        if (!"PLAYING".equals(rooms.lockActiveRoomStatus(roomId))) throw new ResponseStatusException(CONFLICT);
        var game = current(roomId, userId);
        if (game.gameId() != gameId) throw new ResponseStatusException(CONFLICT);
        if ("FINISHED".equals(game.status()) || "JUDGMENT_FAILED".equals(game.status())) {
            // 한 명이 먼저 로비로 이동해도 상대방은 결과를 계속 볼 수 있다.
            members.deleteMember(roomId, userId);
            if (members.findMembers(roomId).isEmpty()) rooms.closeRoom(roomId);
            else members.makeRemainingMemberHost(roomId);
            events.publishEvent(new RoomChanged(roomId, true));
            return;
        }
        if (games.cancel(roomId, gameId) != 1) {
            throw new ResponseStatusException(CONFLICT);
        }
        games.setRoomStatus(roomId, "WAITING");
        roomService.leaveRoom(userId, roomId);
    }
}
