package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.dto.StageData;
import com.ssafy.domain.judgment.client.DebateSummaryAiClient;
import com.ssafy.domain.judgment.client.dto.DebateSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 자유토론 요약의 전체 과정: 글로 변환 → AI 호출 → 결과 검사 */
@Component
@RequiredArgsConstructor
public class DebateSummarizer {

    static final String NO_MESSAGE = "자유토론에서 발언하지 않았습니다.";

    private final DebatePromptFormatter formatter;
    private final DebateSummaryAiClient summaryAiClient;

    public DebateSummary summarize(StageData data) {
        boolean aSpoke = hasMessage(data, "A");
        boolean bSpoke = hasMessage(data, "B");
        if (!aSpoke && !bSpoke) {
            return new DebateSummary(NO_MESSAGE, NO_MESSAGE); // 요약할 내용이 없으면 AI를 부르지 않는다
        }

        DebateSummary summary = summaryAiClient.summarize(formatter.forSummary(data));
        if (summary == null) {
            throw new IllegalStateException("AI 요약 응답이 비어 있습니다.");
        }
        return new DebateSummary(
                aSpoke ? oneLine(summary.summaryA()) : NO_MESSAGE,
                bSpoke ? oneLine(summary.summaryB()) : NO_MESSAGE);
    }

    private boolean hasMessage(StageData data, String side) {
        return data.messages().stream().anyMatch(m -> side.equals(m.side()));
    }

    private String oneLine(String summary) {
        if (summary == null || summary.isBlank()) {
            throw new IllegalStateException("AI 요약 응답이 비어 있습니다.");
        }
        return summary.replaceAll("\\s+", " ").strip();
    }
}
