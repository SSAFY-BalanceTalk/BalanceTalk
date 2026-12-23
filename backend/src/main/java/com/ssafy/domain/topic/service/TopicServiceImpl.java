package com.ssafy.domain.topic.service;

import com.ssafy.domain.topic.dto.CategoryResponse;
import com.ssafy.domain.topic.dto.TopicForm;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.mapper.CategoryMapper;
import com.ssafy.domain.topic.mapper.TopicMapper;
import com.ssafy.domain.topic.model.Topic;
import com.ssafy.global.exception.BusinessException;
import com.ssafy.global.exception.ErrorCode;
import com.ssafy.global.image.ImageStorage;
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
    private final ImageStorage imageStorage;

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
                .orElseThrow(() -> new BusinessException(ErrorCode.TOPIC_NOT_FOUND));
        return TopicResponse.from(topic);
    }

    @Override
    @Transactional
    public TopicResponse createTopic(TopicForm form) {
        validateCategory(form.categoryId());
        Topic topic = Topic.of(form, imageStorage.store(form.sideAImage()), imageStorage.store(form.sideBImage()));
        topicMapper.createTopic(topic);
        return TopicResponse.from(topic);
    }

    @Override
    public Topic pickRandomTopic(long categoryId) {
        validateCategory(categoryId);
        return topicMapper.getRandomTopicByCategoryId(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TOPIC_NOT_AVAILABLE));
    }

    private void validateCategory(long categoryId) {
        categoryMapper.getCategoryById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}