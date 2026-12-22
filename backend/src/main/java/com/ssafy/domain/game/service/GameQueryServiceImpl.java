package com.ssafy.domain.game.service;

import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.StageData;
import com.ssafy.domain.game.model.GameStage;
import org.springframework.stereotype.Service;

/** 임시 구현. games, arguments, chat_messages 테이블이 생기면 게임 담당자가 내용을 채운다. */
@Service
public class GameQueryServiceImpl implements GameQueryService {

    @Override
    public StageData getStageData(long gameId, GameStage stage) {
        throw new UnsupportedOperationException("GameQueryService.getStageData가 아직 구현되지 않았습니다.");
    }

    @Override
    public GameJudgmentData getJudgmentData(long gameId) {
        throw new UnsupportedOperationException("GameQueryService.getJudgmentData가 아직 구현되지 않았습니다.");
    }
}
