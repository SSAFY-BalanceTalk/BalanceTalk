package com.ssafy.domain.topic.dto;

import com.ssafy.domain.topic.model.SuggestionStatus;
import com.ssafy.domain.topic.model.TopicSuggestion;

import java.time.LocalDateTime;

public record TopicSuggestionResponse(
        Long id,
        String nickname,
        Long categoryId,
        String question,
        String assumptions,
        String sideALabel,
        String sideBLabel,
        String sideAImageUrl,
        String sideBImageUrl,
        SuggestionStatus status,
        String rejectReason,
        LocalDateTime createdAt
) {
    public static TopicSuggestionResponse from(TopicSuggestion s) {
        return new TopicSuggestionResponse(s.getId(), s.getNickname(), s.getCategoryId(),
                s.getQuestion(), s.getAssumptions(), s.getSideALabel(), s.getSideBLabel(),
                s.getSideAImageUrl(), s.getSideBImageUrl(), s.getStatus(), s.getRejectReason(), s.getCreatedAt());
    }
}
