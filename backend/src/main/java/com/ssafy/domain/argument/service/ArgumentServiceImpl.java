package com.ssafy.domain.argument.service;

import com.ssafy.domain.argument.mapper.ArgumentMapper;
import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.game.service.GameService;
import com.ssafy.domain.room.event.RoomChanged;
import com.ssafy.domain.room.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class ArgumentServiceImpl implements ArgumentService {
    private final ArgumentMapper arguments;
    private final RoomMapper rooms;
    private final GameService games;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public GameResponse submit(long roomId, long gameId, long userId, GameStage stage, String content) {
        if (stage != GameStage.OPENING && stage != GameStage.CLOSING) {
            throw new ResponseStatusException(BAD_REQUEST);
        }
        // 타이머, 건너뛰기, 퇴장과 같은 잠금으로 두 번째 제출과 단계 전환을 묶는다.
        if (!"PLAYING".equals(rooms.lockActiveRoomStatus(roomId))) {
            throw new ResponseStatusException(CONFLICT);
        }
        var game = games.current(roomId, userId);
        if (game.gameId() != gameId || game.stage() != stage || !"PLAYING".equals(game.status())
                || game.myArgument() != null || arguments.insert(gameId, userId, stage, content) != 1) {
            throw new ResponseStatusException(CONFLICT);
        }
        if (game.opponentSubmitted()) games.completeArguments(roomId, gameId, stage);
        events.publishEvent(new RoomChanged(roomId, false));
        return games.current(roomId, userId);
    }
}
