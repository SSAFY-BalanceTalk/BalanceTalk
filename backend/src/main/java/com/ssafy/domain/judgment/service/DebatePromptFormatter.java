package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.dto.DebateMessage;
import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.StageData;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/** 토론 데이터를 AI에게 보낼 글로 바꾼다. 형식은 prompts/*.txt의 설명과 같아야 한다. */
@Component
public class DebatePromptFormatter {

    /** 최종 판정용: 1~3단계 전체 */
    public String forJudgment(GameJudgmentData data) {
        return """
                %s

                [1단계: 핵심 근거]
                [A-OPENING] A: %s
                [B-OPENING] B: %s

                [2단계: 자유토론]
                %s

                [3단계: 최후 변론]
                [A-CLOSING] A: %s
                [B-CLOSING] B: %s
                """.formatted(
                topic(data.question(), data.assumptions(), data.sideALabel(), data.sideBLabel()),
                argument(data.playerA().openingArgument()),
                argument(data.playerB().openingArgument()),
                chat(data.messages()),
                argument(data.playerA().closingArgument()),
                argument(data.playerB().closingArgument()));
    }

    /** 2단계 요약용: 자유토론 채팅만 */
    public String forSummary(StageData data) {
        return """
                %s

                [2단계: 자유토론]
                %s
                """.formatted(
                topic(data.question(), data.assumptions(), data.sideALabel(), data.sideBLabel()),
                chat(data.messages()));
    }

    private String topic(String question, String assumptions, String sideALabel, String sideBLabel) {
        return """
                [주제] %s
                [전제 조건] %s
                [A의 선택지] %s
                [B의 선택지] %s""".formatted(
                oneLine(question),
                isBlank(assumptions) ? "(없음)" : oneLine(assumptions),
                oneLine(sideALabel),
                oneLine(sideBLabel));
    }

    private String argument(String content) {
        return isBlank(content) ? "(미제출)" : oneLine(content);
    }

    private String chat(List<DebateMessage> messages) {
        if (messages.isEmpty()) {
            return "(메시지 없음)";
        }
        return messages.stream()
                .map(m -> "[%d] %s: %s".formatted(m.messageId(), m.side(), oneLine(m.content())))
                .collect(Collectors.joining("\n"));
    }

    /**
     * 줄바꿈을 공백으로 바꿔 발언 하나를 한 줄로 만든다.
     * 참가자가 줄을 바꿔 "[102] B: ..."처럼 상대의 발언을 꾸며 내는 것을 막는다.
     */
    private String oneLine(String text) {
        return text.replaceAll("(?U)\\s+", " ").strip();
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
