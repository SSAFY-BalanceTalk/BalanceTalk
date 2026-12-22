package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.judgment.client.JudgmentAiClient;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.client.dto.PlayerEvaluation;
import com.ssafy.domain.judgment.client.dto.Scores;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** 판정의 전체 과정: 글로 변환 → AI 채점 → 응답 검사 → 총점과 승자 계산. DB는 쓰지 않는다. */
@Component
@RequiredArgsConstructor
public class DebateJudge {

    /** 완전한 동점이면 한 번 더 판정한다. */
    private static final int MAX_ROUNDS = 2;

    private final DebatePromptFormatter formatter;
    private final JudgmentAiClient judgmentAiClient;
    private final JudgmentScorer scorer;
    private final MessageIdFilter messageIdFilter;

    public Verdict judge(GameJudgmentData data) {
        String debate = formatter.forJudgment(data);

        for (int round = 1; round <= MAX_ROUNDS; round++) {
            JudgmentResult result = judgmentAiClient.judge(debate);
            validate(result);

            Scores a = result.playerA().scores();
            Scores b = result.playerB().scores();
            int scoreA = scorer.total(a);
            int scoreB = scorer.total(b);
            Optional<String> winner = scorer.winner(a, b);

            if (winner.isPresent()) {
                return new Verdict(winner.get(), scoreA, scoreB, messageIdFilter.keepRealIds(result, data));
            }
        }
        throw new IllegalStateException("다시 판정해도 동점이라 승자를 정할 수 없습니다.");
    }

    private void validate(JudgmentResult result) {
        if (result == null) {
            throw new IllegalStateException("AI 판정 응답이 비어 있습니다.");
        }
        if (result.status() != JudgmentResult.Status.SUCCESS) {
            throw new IllegalStateException("AI가 판정하지 못했습니다: " + result.errorReason());
        }
        if (hasNoScores(result.playerA()) || hasNoScores(result.playerB())) {
            throw new IllegalStateException("AI 판정 응답에 참가자의 점수가 없습니다.");
        }
        if (result.judgmentSummary() == null || result.judgmentSummary().isBlank()) {
            throw new IllegalStateException("AI 판정 응답에 종합 평가가 없습니다.");
        }
    }

    private boolean hasNoScores(PlayerEvaluation player) {
        return player == null || player.scores() == null;
    }
}
