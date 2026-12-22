package com.ssafy.domain.game.service;

import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.StageData;
import com.ssafy.domain.game.model.GameStage;

/** AI 요약과 판정에 필요한 경기 데이터 조회 */
public interface GameQueryService {

    /** 단계별 요약용 데이터 */
    StageData getStageData(long gameId, GameStage stage);

    /** 최종 판정용 전체 데이터 */
    GameJudgmentData getJudgmentData(long gameId);
}
