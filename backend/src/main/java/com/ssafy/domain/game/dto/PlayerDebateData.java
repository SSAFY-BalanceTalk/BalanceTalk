package com.ssafy.domain.game.dto;

/** 참가자 한 명의 변론. 제출하지 않은 변론은 null */
public record PlayerDebateData(
        Long userId,
        String openingArgument,
        String closingArgument
) {
}
