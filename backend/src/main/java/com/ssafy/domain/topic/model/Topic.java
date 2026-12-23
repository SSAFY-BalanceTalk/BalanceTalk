package com.ssafy.domain.topic.model;

import com.ssafy.domain.topic.dto.TopicForm;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class Topic {
    private long id;
    private long categoryId;
    private String question;
    private String assumptions;
    private String sideALabel;
    private String sideBLabel;
    private String sideAImageUrl; // 입장별 카드 이미지 경로 (없으면 null)
    private String sideBImageUrl;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static Topic of(TopicForm form, String sideAImageUrl, String sideBImageUrl) {
        Topic topic = new Topic();
        topic.categoryId = form.categoryId();
        topic.question = form.question();
        topic.assumptions = form.assumptions();
        topic.sideALabel = form.sideALabel();
        topic.sideBLabel = form.sideBLabel();
        topic.sideAImageUrl = sideAImageUrl;
        topic.sideBImageUrl = sideBImageUrl;
        return topic;
    }
}