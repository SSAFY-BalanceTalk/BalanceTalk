package com.ssafy.domain.topic.dto;

public record TopicResponse(
        Long id,
        Long categoryId,
        String question,
        String assumptions,
        String sideALabel,
        String sideBLabel
) {
}