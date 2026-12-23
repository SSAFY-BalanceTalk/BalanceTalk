package com.ssafy.domain.topic.model;

import com.ssafy.domain.topic.dto.TopicForm;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 사용자가 제안한 주제. 승인되면 내용이 topics로 복사된다. */
@Getter
@NoArgsConstructor
public class TopicSuggestion {
    private long id;
    private long userId;
    private String nickname; // 제안한 회원의 현재 닉네임 (조회할 때만 채워짐)
    private long categoryId;
    private String question;
    private String assumptions;
    private String sideALabel;
    private String sideBLabel;
    private String sideAImageUrl;
    private String sideBImageUrl;
    private SuggestionStatus status;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public static TopicSuggestion of(long userId, TopicForm form, String sideAImageUrl, String sideBImageUrl) {
        TopicSuggestion suggestion = new TopicSuggestion();
        suggestion.userId = userId;
        suggestion.categoryId = form.categoryId();
        suggestion.question = form.question();
        suggestion.assumptions = form.assumptions();
        suggestion.sideALabel = form.sideALabel();
        suggestion.sideBLabel = form.sideBLabel();
        suggestion.sideAImageUrl = sideAImageUrl;
        suggestion.sideBImageUrl = sideBImageUrl;
        return suggestion;
    }
}
