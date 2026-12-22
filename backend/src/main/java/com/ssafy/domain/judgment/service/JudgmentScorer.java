package com.ssafy.domain.judgment.service;

import com.ssafy.domain.judgment.client.dto.Scores;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** AI가 준 항목별 점수로 총점과 승자를 계산한다. */
@Component
public class JudgmentScorer {

    /** 총점이 같을 때 비교하는 순서 */
    private static final List<ScoreCriterion> TIE_BREAK_ORDER = List.of(
            ScoreCriterion.REBUTTAL,
            ScoreCriterion.LOGIC,
            ScoreCriterion.DEFENSE,
            ScoreCriterion.EVIDENCE
    );

    /** 100점 만점 총점. 점수가 null인 항목은 배점에서도 빼고 환산한다. */
    public int total(Scores scores) {
        int earned = 0;
        int max = 0;

        for (ScoreCriterion criterion : ScoreCriterion.values()) {
            Integer score = criterion.scoreOf(scores);
            if (score == null) {
                continue;
            }
            earned += score;
            max += criterion.maxScore();
        }
        return Math.round(earned * 100f / max);
    }

    /** 승자 "A" 또는 "B". 모든 비교에서 동점이면 빈 값이다. */
    public Optional<String> winner(Scores a, Scores b) {
        int totalA = total(a);
        int totalB = total(b);
        if (totalA != totalB) {
            return Optional.of(totalA > totalB ? "A" : "B");
        }

        for (ScoreCriterion criterion : TIE_BREAK_ORDER) {
            Integer scoreA = criterion.scoreOf(a);
            Integer scoreB = criterion.scoreOf(b);
            if (scoreA == null || scoreB == null || scoreA.equals(scoreB)) {
                continue;
            }
            return Optional.of(scoreA > scoreB ? "A" : "B");
        }
        return Optional.empty();
    }
}
