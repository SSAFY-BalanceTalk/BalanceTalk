package com.ssafy.domain.topic.service;

import com.ssafy.domain.topic.dto.CategoryResponse;
import com.ssafy.domain.topic.dto.TopicForm;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.model.Topic;

import java.util.List;

public interface TopicService {
    List<CategoryResponse> getCategories();
    List<TopicResponse> getTopicsByCategory(long categoryId);
    TopicResponse getTopic(long topicId);

    // 아래는 관리자만 호출한다 (SecurityConfig의 /api/admin/**)
    TopicResponse createTopic(TopicForm form);
    void updateTopic(long topicId, TopicForm form, boolean removeSideAImage, boolean removeSideBImage);
    void deleteTopic(long topicId);

    // 게임 담당 팀원이 게임 시작 시 호출 (API로는 안 열어요)
    Topic pickRandomTopic(long categoryId);
}