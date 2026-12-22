package com.ssafy.domain.judgment.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 경기 한 판의 AI 판정. 경기마다 하나만 있고, 재시도할 때도 같은 행을 쓴다. */
@Getter
@NoArgsConstructor
public class Judgment {
    private long id;
    private long gameId;
    private JudgmentStatus status;
    private String winnerSide;      // "A" 또는 "B". 완료 전에는 NULL
    private Long winnerUserId;
    private Integer scoreA;
    private Integer scoreB;
    private String summary;         // 종합 평가
    private String detail;          // 항목별 점수와 사유 (JSON 문자열)
    private String errorReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 판정이 끝났을 때 저장할 값 */
    public static Judgment completed(long gameId, String winnerSide, long winnerUserId,
                                     int scoreA, int scoreB, String summary, String detail) {
        Judgment judgment = new Judgment();
        judgment.gameId = gameId;
        judgment.status = JudgmentStatus.COMPLETED;
        judgment.winnerSide = winnerSide;
        judgment.winnerUserId = winnerUserId;
        judgment.scoreA = scoreA;
        judgment.scoreB = scoreB;
        judgment.summary = summary;
        judgment.detail = detail;
        return judgment;
    }
}
