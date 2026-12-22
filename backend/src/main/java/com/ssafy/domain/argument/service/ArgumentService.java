package com.ssafy.domain.argument.service;

import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.model.GameStage;

public interface ArgumentService {
    GameResponse submit(long roomId, long gameId, long userId, GameStage stage, String content);
}
