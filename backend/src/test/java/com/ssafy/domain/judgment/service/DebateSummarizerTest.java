package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.dto.DebateMessage;
import com.ssafy.domain.game.dto.StageData;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.client.DebateSummaryAiClient;
import com.ssafy.domain.judgment.client.dto.DebateSummary;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** 가짜 AI(mock)를 넣어 실제 호출 없이 실행되는 단위 테스트 */
class DebateSummarizerTest {

    private final DebateSummaryAiClient ai = mock(DebateSummaryAiClient.class);
    private final DebateSummarizer summarizer = new DebateSummarizer(new DebatePromptFormatter(), ai);

    private final DebateMessage messageA = new DebateMessage(101L, "A", "에어컨이 있다.", null);
    private final DebateMessage messageB = new DebateMessage(102L, "B", "실내에서만 통한다.", null);

    @Test
    void AI가_줄바꿈을_넣어도_한_줄로_만든다() {
        when(ai.summarize(anyString())).thenReturn(new DebateSummary("더위는\n피할 수 있다.", "겨울이 낫다."));

        DebateSummary summary = summarizer.summarize(data(messageA, messageB));

        assertThat(summary.summaryA()).isEqualTo("더위는 피할 수 있다.");
        assertThat(summary.summaryB()).isEqualTo("겨울이 낫다.");
    }

    @Test
    void 발언하지_않은_참가자는_정해진_문구를_쓴다() {
        when(ai.summarize(anyString())).thenReturn(new DebateSummary("더위는 피할 수 있다.", "AI가 지어낸 주장"));

        assertThat(summarizer.summarize(data(messageA)).summaryB()).isEqualTo(DebateSummarizer.NO_MESSAGE);
    }

    @Test
    void 채팅이_없으면_AI를_부르지_않는다() {
        DebateSummary summary = summarizer.summarize(data());

        assertThat(summary.summaryA()).isEqualTo(DebateSummarizer.NO_MESSAGE);
        verifyNoInteractions(ai);
    }

    @Test
    void AI_응답이_비어_있으면_예외다() {
        when(ai.summarize(anyString())).thenReturn(new DebateSummary(" ", "겨울이 낫다."));

        assertThatThrownBy(() -> summarizer.summarize(data(messageA, messageB)))
                .isInstanceOf(IllegalStateException.class);
    }

    private StageData data(DebateMessage... messages) {
        return new StageData(1L, GameStage.FREE_DEBATE, "평생 한 계절만 살아야 한다면?", null,
                "평생 여름", "평생 겨울", 10L, 20L, null, null, List.of(messages));
    }
}
