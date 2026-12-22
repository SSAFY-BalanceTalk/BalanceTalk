package com.ssafy.domain.judgment.service;

import com.ssafy.domain.judgment.client.dto.ScoreItem;
import com.ssafy.domain.judgment.client.dto.Scores;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** AI와 DB 없이 실행되는 단위 테스트 */
class JudgmentScorerTest {

    private final JudgmentScorer scorer = new JudgmentScorer();

    // 실제 AI 판정에서 나온 점수
    private final Scores a = scores(14, 9, 12, 10, 10, 7, 3, 5);
    private final Scores b = scores(15, 9, 15, 7, 10, 7, 3, 5);

    @Test
    void 총점이_높은_쪽이_승자다() {
        assertThat(scorer.total(a)).isEqualTo(70);
        assertThat(scorer.total(b)).isEqualTo(71);
        assertThat(scorer.winner(a, b)).contains("B");
        assertThat(scorer.winner(b, a)).contains("A");
    }

    @Test
    void null인_항목은_배점에서_빼고_환산한다() {
        Scores noRebuttal = scores(14, 9, null, 10, 10, 7, 3, 5); // 58점 / 80점

        assertThat(scorer.total(noRebuttal)).isEqualTo(73);
    }

    @Test
    void 총점이_같으면_반박_점수가_높은_쪽이_승자다() {
        Scores sameTotal = scores(15, 9, 12, 10, 10, 7, 3, 5); // 71점, 반박 12점

        assertThat(scorer.total(sameTotal)).isEqualTo(scorer.total(b));
        assertThat(scorer.winner(sameTotal, b)).contains("B");
    }

    @Test
    void 모든_점수가_같으면_승자가_없다() {
        assertThat(scorer.winner(a, a)).isEmpty();
    }

    @Test
    void 배점을_벗어난_점수는_예외다() {
        assertThatThrownBy(() -> scorer.total(scores(25, 9, 12, 10, 10, 7, 3, 5)))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> scorer.total(scores(-1, 9, 12, 10, 10, 7, 3, 5)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 반박과_방어가_아닌_항목이_null이면_예외다() {
        assertThatThrownBy(() -> scorer.total(scores(null, 9, 12, 10, 10, 7, 3, 5)))
                .isInstanceOf(IllegalStateException.class);
    }

    /** 순서: 논리성, 근거, 반박, 방어, 일관성, 설득력, 창의성, 태도 */
    private static Scores scores(Integer logic, Integer evidence, Integer rebuttal, Integer defense,
                                 Integer consistency, Integer persuasion, Integer creativity, Integer attitude) {
        return new Scores(item(logic), item(evidence), item(rebuttal), item(defense),
                item(consistency), item(persuasion), item(creativity), item(attitude));
    }

    private static ScoreItem item(Integer score) {
        return new ScoreItem("테스트 사유", score, List.of());
    }
}
