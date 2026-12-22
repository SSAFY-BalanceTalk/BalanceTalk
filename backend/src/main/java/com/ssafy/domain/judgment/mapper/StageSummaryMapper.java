package com.ssafy.domain.judgment.mapper;

import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.model.StageSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StageSummaryMapper {
    /** 저장한다. 같은 경기·단계의 요약이 이미 있으면 새 내용으로 바꾼다. */
    void saveStageSummary(StageSummary summary);

    StageSummary getStageSummary(@Param("gameId") long gameId, @Param("stage") GameStage stage);
}
