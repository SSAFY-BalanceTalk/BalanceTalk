package com.ssafy.domain.game.service;

import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.model.GameStage;

public interface GameService {
    GameResponse start(long roomId, long userId);
    GameResponse current(long roomId, long userId);
    GameResponse vote(long roomId, long gameId, long userId, GameStage stage, boolean agreed);
    void completeArguments(long roomId, long gameId, GameStage stage);
    void expire(long roomId);
    void leave(long roomId, long gameId, long userId);
}
