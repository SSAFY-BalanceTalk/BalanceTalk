package com.ssafy.domain.judgment.mapper;

import com.ssafy.domain.judgment.model.Judgment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface JudgmentMapper {
    /** 판정 시작(PROCESSING). 이미 판정이 있는 경기면 DuplicateKeyException이 난다. */
    void createJudgment(long gameId);

    Judgment getJudgmentByGameId(long gameId);

    /** 실패한 판정만 다시 PROCESSING으로 바꾼다. 바뀐 행 수(0 또는 1)를 반환한다. */
    int restartJudgment(long gameId);

    /** 진행 중인 판정만 완료로 바꾼다. 바뀐 행 수를 반환한다. */
    int completeJudgment(Judgment judgment);

    /** 진행 중인 판정만 실패로 바꾼다. 바뀐 행 수를 반환한다. */
    int failJudgment(@Param("gameId") long gameId, @Param("errorReason") String errorReason);
}
