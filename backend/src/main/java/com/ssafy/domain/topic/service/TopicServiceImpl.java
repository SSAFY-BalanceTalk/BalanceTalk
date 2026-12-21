package com.ssafy.domain.topic.service;

import com.ssafy.domain.topic.dto.CategoryResponse;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.mapper.CategoryMapper;
import com.ssafy.domain.topic.mapper.TopicMapper;
import com.ssafy.domain.topic.model.Topic;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TopicServiceImpl implements TopicService {

    private final CategoryMapper categoryMapper;
    private final TopicMapper topicMapper;

    @Override
    public List<CategoryResponse> getCategories() {
        return categoryMapper.getCategories().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Override
    public List<TopicResponse> getTopicsByCategory(long categoryId) {
        validateCategory(categoryId);
        return topicMapper.getTopicsByCategoryId(categoryId).stream()
                .map(TopicResponse::from)
                .toList();
    }

    @Override
    public TopicResponse getTopic(long topicId) {
        Topic topic = topicMapper.getTopicById(topicId)
                .orElseThrow(() -> new IllegalArgumentException("주제를 찾을 수 없습니다."));
        return TopicResponse.from(topic);
    }

    @Override
    public Topic pickRandomTopic(long categoryId) {
        validateCategory(categoryId);
        return topicMapper.getRandomTopicByCategoryId(categoryId)
                .orElseThrow(() -> new IllegalStateException("이 카테고리에 사용할 수 있는 주제가 없습니다."));
    }

    private void validateCategory(long categoryId) {
        categoryMapper.getCategoryById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다."));
    }
}