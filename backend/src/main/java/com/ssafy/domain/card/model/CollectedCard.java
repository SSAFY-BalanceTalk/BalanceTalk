package com.ssafy.domain.card.model;

import com.ssafy.domain.card.dto.CardCreateCommand;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class CollectedCard {
    private long id;
    private long userId;
    private long gameId;
    private Long topicId;          // NULL 가능이라 Long
    private String categoryName;
    private String topicQuestion;
    private String myClaim;
    private String opponentClaim;
    private String opponentNickname; // 획득 당시 닉네임이라 나중에 바뀌어도 그대로 둔다
    private String myClaimImageUrl;
    private Integer score;
    private String openingArgument;
    private String aiSummary;
    private String closingArgument;
    private LocalDateTime acquiredAt;

    public static CollectedCard from(CardCreateCommand c) {
        CollectedCard card = new CollectedCard();
        card.userId = c.userId();
        card.gameId = c.gameId();
        card.topicId = c.topicId();
        card.categoryName = c.categoryName();
        card.topicQuestion = c.topicQuestion();
        card.myClaim = c.myClaim();
        card.opponentClaim = c.opponentClaim();
        card.opponentNickname = c.opponentNickname();
        card.myClaimImageUrl = c.myClaimImageUrl();
        card.score = c.score();
        card.openingArgument = c.openingArgument();
        card.aiSummary = c.aiSummary();
        card.closingArgument = c.closingArgument();
        return card;
    }
}
