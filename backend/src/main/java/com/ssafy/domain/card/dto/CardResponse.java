package com.ssafy.domain.card.dto;

import com.ssafy.domain.card.model.CollectedCard;

import java.time.LocalDateTime;

public record CardResponse(
        Long id,
        String categoryName,
        String topicQuestion,
        String myClaim,
        String opponentClaim,
        String myClaimImageUrl,
        Integer score,
        String openingArgument,
        String aiSummary,
        String closingArgument,
        LocalDateTime acquiredAt
) {
    public static CardResponse from(CollectedCard card) {
        return new CardResponse(card.getId(), card.getCategoryName(), card.getTopicQuestion(),
                card.getMyClaim(), card.getOpponentClaim(), card.getMyClaimImageUrl(), card.getScore(),
                card.getOpeningArgument(), card.getAiSummary(), card.getClosingArgument(),
                card.getAcquiredAt());
    }
}