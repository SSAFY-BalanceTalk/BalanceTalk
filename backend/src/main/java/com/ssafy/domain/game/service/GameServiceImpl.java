package com.ssafy.domain.game.service;

import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.mapper.GameMapper;
import com.ssafy.domain.game.model.Game;
import com.ssafy.domain.game.model.GameStage;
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
        game.setEndsAt(Instant.now().plusSeconds(rooms.findSettings(roomId).openingSeconds()));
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
        if (game.mySkip() == agreed) return game;
        if (agreed && game.opponentSkip()) {
            var settings = rooms.findSettings(roomId);
            var now = Instant.now();
            switch (stage) {
                case OPENING -> games.advance(gameId, GameStage.FREE_DEBATE, "PLAYING",
                        now.plusSeconds(settings.debateSeconds()));
                case FREE_DEBATE -> games.advance(gameId, GameStage.CLOSING, "PLAYING",
                        now.plusSeconds(settings.closingSeconds()));
                case CLOSING -> games.advance(gameId, stage, "JUDGING", now);
            }
            games.resetVotes(gameId);
        } else {
            games.vote(gameId, userId, agreed);
        }
        events.publishEvent(new RoomChanged(roomId, false));
        return current(roomId, userId);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void leave(long roomId, long gameId, long userId) {
        // 대기방 퇴장과 동일한 순서로 잠그고, 이전 경기의 요청은 거절한다.
        members.lockUser(userId);
        if (!"PLAYING".equals(rooms.lockActiveRoomStatus(roomId))
                || current(roomId, userId).gameId() != gameId || games.cancel(roomId, gameId) != 1) {
            throw new ResponseStatusException(CONFLICT);
        }
        games.setRoomStatus(roomId, "WAITING");
        roomService.leaveRoom(userId, roomId);
    }
}
