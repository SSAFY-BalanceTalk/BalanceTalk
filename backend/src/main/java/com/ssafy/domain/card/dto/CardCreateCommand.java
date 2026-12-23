package com.ssafy.domain.card.dto;

public record CardCreateCommand(
        long userId,            // 승자
        long gameId,
        Long topicId,
        String categoryName,
        String topicQuestion,
        String myClaim,
        String opponentClaim,
        String opponentNickname, // 획득 당시 상대 닉네임 (없으면 null)
        String myClaimImageUrl, // 승자 입장의 이미지 경로 (없으면 null)
        int score,
        String openingArgument,
        String aiSummary,       // 승자 쪽 중간요약
        String closingArgument
) {}
