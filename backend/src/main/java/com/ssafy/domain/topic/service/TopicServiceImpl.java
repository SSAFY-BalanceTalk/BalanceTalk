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
import org.springframework.web.multipart.MultipartFile;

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
        return TopicResponse.from(getActiveTopic(topicId));
    }

    @Override
    @Transactional
    public TopicResponse createTopic(TopicForm form) {
        validateCategory(form.categoryId());
        Topic topic = Topic.of(form, imageStorage.store(form.sideAImage()), imageStorage.store(form.sideBImage()));
        topicMapper.createTopic(topic);
        return TopicResponse.from(topic);
    }

    /** 새 이미지를 올리지 않으면 쓰던 이미지를 그대로 둔다. 진행 중인 경기의 문구는 시작할 때 복사했으므로 바뀌지 않는다. */
    @Override
    @Transactional
    public void updateTopic(long topicId, TopicForm form, boolean removeSideAImage, boolean removeSideBImage) {
        Topic current = getActiveTopic(topicId);
        validateCategory(form.categoryId());
        Topic changed = Topic.of(form,
                nextImage(current.getSideAImageUrl(), form.sideAImage(), removeSideAImage),
                nextImage(current.getSideBImageUrl(), form.sideBImage(), removeSideBImage));
        requireChanged(topicMapper.updateTopic(topicId, changed));
        // 방은 자기 카테고리의 주제만 쓸 수 있다.
        if (current.getCategoryId() != changed.getCategoryId()) {
            topicMapper.clearSelectedTopic(topicId);
        }
    }

    /** 지난 경기와 승리 카드가 주제를 참조하므로 행은 남기고 상태만 바꾼다. */
    @Override
    @Transactional
    public void deleteTopic(long topicId) {
        requireChanged(topicMapper.deleteTopic(topicId));
        topicMapper.clearSelectedTopic(topicId);
    }

    @Override
    public Topic pickRandomTopic(long categoryId) {
        validateCategory(categoryId);
        return topicMapper.getRandomTopicByCategoryId(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TOPIC_NOT_AVAILABLE));
    }

    // 이미 받은 승리 카드가 예전 이미지를 쓰고 있을 수 있어서, 바꾸거나 빼도 파일은 지우지 않는다.
    private String nextImage(String current, MultipartFile uploaded, boolean remove) {
        String stored = imageStorage.store(uploaded);
        return stored != null || remove ? stored : current;
    }

    private Topic getActiveTopic(long topicId) {
        return topicMapper.getTopicById(topicId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TOPIC_NOT_FOUND));
    }

    private void requireChanged(int rows) {
        if (rows == 0) {
            throw new BusinessException(ErrorCode.TOPIC_NOT_FOUND);
        }
    }

    private void validateCategory(long categoryId) {
        categoryMapper.getCategoryById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}