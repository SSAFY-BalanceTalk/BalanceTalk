package com.ssafy.domain.judgment.service;

import com.ssafy.domain.judgment.client.dto.ScoreItem;
import com.ssafy.domain.judgment.client.dto.Scores;

import java.util.function.Function;

/** 평가 항목별 배점. prompts/judge-system.txt의 배점과 같아야 한다. */
public enum ScoreCriterion {
    LOGIC(20, false, Scores::logic),
    EVIDENCE(15, false, Scores::evidence),
    REBUTTAL(20, true, Scores::rebuttal),
    DEFENSE(15, true, Scores::defense),
    CONSISTENCY(10, false, Scores::consistency),
    PERSUASION(10, false, Scores::persuasion),
    CREATIVITY(5, false, Scores::creativity),
    ATTITUDE(5, false, Scores::attitude);

    private final int maxScore;
    private final boolean nullable; // 평가할 기회가 없었을 때 null을 허용하는 항목인지
    private final Function<Scores, ScoreItem> getter;

    ScoreCriterion(int maxScore, boolean nullable, Function<Scores, ScoreItem> getter) {
        this.maxScore = maxScore;
        this.nullable = nullable;
        this.getter = getter;
    }

    public int maxScore() {
        return maxScore;
    }

    /** 이 항목의 점수를 꺼낸다. AI가 채점 규칙을 어겼다면 예외를 던진다. */
    public Integer scoreOf(Scores scores) {
        ScoreItem item = getter.apply(scores);
        if (item == null || (item.score() == null && !nullable)) {
            throw new IllegalStateException(name() + " 점수가 없습니다.");
        }

        Integer score = item.score();
        if (score != null && (score < 0 || score > maxScore)) {
            throw new IllegalStateException(name() + " 점수가 범위를 벗어났습니다: " + score);
        }
        return score;
    }
}
