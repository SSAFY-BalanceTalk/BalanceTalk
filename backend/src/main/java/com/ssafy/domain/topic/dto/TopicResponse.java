package com.ssafy.domain.topic.dto;

import com.ssafy.domain.topic.model.Topic;

public record TopicResponse(
        Long id,
        Long categoryId,
        String question,
        String assumptions,
        String sideALabel,
        String sideBLabel,
        String sideAImageUrl,
        String sideBImageUrl
) {
    public static TopicResponse from(Topic topic) {
        return new TopicResponse(topic.getId(), topic.getCategoryId(), topic.getQuestion(),
                topic.getAssumptions(), topic.getSideALabel(), topic.getSideBLabel(),
                topic.getSideAImageUrl(), topic.getSideBImageUrl());
    }
}