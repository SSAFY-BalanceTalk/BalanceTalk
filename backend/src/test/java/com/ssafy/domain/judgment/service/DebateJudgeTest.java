package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.dto.DebateMessage;
import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.PlayerDebateData;
import com.ssafy.domain.judgment.client.JudgmentAiClient;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.client.dto.JudgmentResult.KeyMoment;
import com.ssafy.domain.judgment.client.dto.JudgmentResult.Status;
import com.ssafy.domain.judgment.client.dto.PlayerEvaluation;
import com.ssafy.domain.judgment.client.dto.ScoreItem;
import com.ssafy.domain.judgment.client.dto.Scores;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 가짜 AI를 넣어 실행하는 단위 테스트 */
class DebateJudgeTest {

    private final JudgmentAiClient ai = mock(JudgmentAiClient.class);
    private final DebateJudge judge = new DebateJudge(
            new DebatePromptFormatter(), ai, new JudgmentScorer(), new MessageIdFilter());

    // A는 최후 변론을 제출하지 않았다
    private final GameJudgmentData data = new GameJudgmentData(1L, 1L, "주제", null, "여름", "겨울",
            new PlayerDebateData(10L, "여름이 좋다.", null),
            new PlayerDebateData(20L, "겨울이 좋다.", "겨울이 쾌적하다."),
            List.of(new DebateMessage(101L, "A", "에어컨이 있다.", null)));

    @Test
    void 총점이_높은_쪽이_이긴다() {
        when(ai.judge(anyString())).thenReturn(result(14, 15));

        Verdict verdict = judge.judge(data);

        assertThat(verdict.winnerSide()).isEqualTo("B");
        assertThat(verdict.winnerScore()).isEqualTo(verdict.scoreB()).isGreaterThan(verdict.scoreA());
    }

    @Test
    void 완전히_동점이면_한_번_더_판정한다() {
        when(ai.judge(anyString())).thenReturn(result(14, 14), result(16, 14));

        assertThat(judge.judge(data).winnerSide()).isEqualTo("A");
        verify(ai, times(2)).judge(anyString());
    }

    @Test
    void 두_번_모두_동점이면_예외다() {
        when(ai.judge(anyString())).thenReturn(result(14, 14));

        assertThatThrownBy(() -> judge.judge(data)).isInstanceOf(IllegalStateException.class);
        verify(ai, times(2)).judge(anyString());
    }

    @Test
    void AI가_지어낸_메시지_ID는_지운다() {
        when(ai.judge(anyString())).thenReturn(result(14, 15));

        JudgmentResult result = judge.judge(data).result();

        // 999는 없는 메시지, A-CLOSING은 제출하지 않은 변론
        assertThat(result.playerA().scores().logic().evidenceMessageIds()).containsExactly("A-OPENING", "101");
        assertThat(result.playerA().bestMessageId()).isNull();
        assertThat(result.keyMoment()).isNull();
    }

    @Test
    void 판정_불가_응답이면_예외다() {
        when(ai.judge(anyString())).thenReturn(
                new JudgmentResult(Status.INSUFFICIENT_DATA, "발언이 없습니다.", null, null, null, null));

        assertThatThrownBy(() -> judge.judge(data)).hasMessageContaining("발언이 없습니다.");
    }

    private static JudgmentResult result(int logicA, int logicB) {
        return new JudgmentResult(Status.SUCCESS, null, player(logicA), player(logicB),
                new KeyMoment("A", "999"), "종합 평가");
    }

    private static PlayerEvaluation player(int logic) {
        Scores scores = new Scores(item(logic), item(9), item(12), item(10), item(10), item(7), item(3), item(5));
        return new PlayerEvaluation(scores, "장점", "개선점", "999");
    }

    private static ScoreItem item(int score) {
        return new ScoreItem("사유", score, List.of("A-OPENING", "101", "999", "A-CLOSING"));
    }
}
