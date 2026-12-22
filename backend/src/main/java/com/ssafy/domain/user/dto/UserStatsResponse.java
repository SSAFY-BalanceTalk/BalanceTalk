package com.ssafy.domain.user.dto;

/** 판정이 끝난 경기 기준 전적. 판정받은 경기가 없으면 averageScore는 null이다. */
public record UserStatsResponse(
        long gameCount,
        long winCount,
        Double averageScore
) {
}
