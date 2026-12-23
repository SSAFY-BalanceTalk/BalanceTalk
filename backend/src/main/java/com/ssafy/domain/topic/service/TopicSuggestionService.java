package com.ssafy.domain.topic.service;

import com.ssafy.domain.topic.dto.TopicForm;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.dto.TopicSuggestionResponse;

import java.util.List;

public interface TopicSuggestionService {
    void suggest(long userId, TopicForm form);
    List<TopicSuggestionResponse> getMySuggestions(long userId);

    // 아래는 관리자만 호출한다 (SecurityConfig의 /api/admin/**)
    List<TopicSuggestionResponse> getPendingSuggestions();
    TopicResponse approve(long suggestionId, TopicForm form, boolean removeSideAImage, boolean removeSideBImage);
    void reject(long suggestionId, String reason);
}
