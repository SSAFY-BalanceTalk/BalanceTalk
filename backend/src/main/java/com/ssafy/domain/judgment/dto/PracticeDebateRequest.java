package com.ssafy.domain.judgment.dto;

import com.ssafy.domain.game.dto.DebateMessage;
import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.PlayerDebateData;
import com.ssafy.domain.game.dto.StageData;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.topic.dto.TopicResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/** 연습용 토론 내용. 제출하지 않은 변론은 null, 채팅이 없으면 빈 리스트 */
public record PracticeDebateRequest(
        @NotNull Long topicId,
        @Size(max = 500) String openingA,
        @Size(max = 500) String openingB,
        @Size(max = 500) String closingA,
        @Size(max = 500) String closingB,
        @NotNull @Size(max = 100) List<@NotNull @Valid Message> messages
) {
    public record Message(
            @NotNull Long messageId,
            @NotNull @Pattern(regexp = "[AB]") String side,
            @NotBlank @Size(max = 300) String content
    ) {
    }

    public StageData toStageData(TopicResponse topic) {
        return new StageData(null, GameStage.FREE_DEBATE, topic.question(), topic.assumptions(),
                topic.sideALabel(), topic.sideBLabel(), null, null, null, null, debateMessages());
    }

    public GameJudgmentData toJudgmentData(TopicResponse topic) {
        return new GameJudgmentData(null, topic.id(), topic.question(), topic.assumptions(),
                topic.sideALabel(), topic.sideBLabel(),
                new PlayerDebateData(null, openingA, closingA),
                new PlayerDebateData(null, openingB, closingB),
                debateMessages());
    }

    private List<DebateMessage> debateMessages() {
        return messages.stream()
                .map(m -> new DebateMessage(m.messageId(), m.side(), m.content(), null))
                .toList();
    }
}
