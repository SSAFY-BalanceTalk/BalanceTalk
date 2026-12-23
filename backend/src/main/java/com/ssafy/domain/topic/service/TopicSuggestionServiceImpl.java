package com.ssafy.domain.topic.service;

import com.ssafy.domain.topic.dto.TopicForm;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.dto.TopicSuggestionResponse;
import com.ssafy.domain.topic.mapper.CategoryMapper;
import com.ssafy.domain.topic.mapper.TopicMapper;
import com.ssafy.domain.topic.mapper.TopicSuggestionMapper;
import com.ssafy.domain.topic.model.SuggestionStatus;
import com.ssafy.domain.topic.model.Topic;
import com.ssafy.domain.topic.model.TopicSuggestion;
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
public class TopicSuggestionServiceImpl implements TopicSuggestionService {

    /** 한 사람이 검토를 기다리게 할 수 있는 제안 수 */
    private static final int MAX_PENDING = 5;

    private final CategoryMapper categoryMapper;
    private final TopicMapper topicMapper;
    private final TopicSuggestionMapper suggestionMapper;
    private final ImageStorage imageStorage;

    @Override
    @Transactional
    public void suggest(long userId, TopicForm form) {
        validateCategory(form.categoryId());
        if (suggestionMapper.countPendingByUserId(userId) >= MAX_PENDING) {
            throw new BusinessException(ErrorCode.TOO_MANY_SUGGESTIONS);
        }
        suggestionMapper.createSuggestion(TopicSuggestion.of(userId, form,
                imageStorage.store(form.sideAImage()), imageStorage.store(form.sideBImage())));
    }

    @Override
    public List<TopicSuggestionResponse> getMySuggestions(long userId) {
        return suggestionMapper.getSuggestionsByUserId(userId).stream()
                .map(TopicSuggestionResponse::from)
                .toList();
    }

    @Override
    public List<TopicSuggestionResponse> getPendingSuggestions() {
        return suggestionMapper.getPendingSuggestions().stream()
                .map(TopicSuggestionResponse::from)
                .toList();
    }

    /** 관리자가 고친 내용으로 주제를 만든다. 새 이미지를 올리지 않으면 제안한 이미지를 그대로 쓴다. */
    @Override
    @Transactional
    public TopicResponse approve(long suggestionId, TopicForm form, boolean removeSideAImage, boolean removeSideBImage) {
        TopicSuggestion suggestion = getSuggestion(suggestionId);
        validateCategory(form.categoryId());
        review(suggestionId, SuggestionStatus.APPROVED, null);
        Topic topic = Topic.of(form,
                finalImage(suggestion.getSideAImageUrl(), form.sideAImage(), removeSideAImage),
                finalImage(suggestion.getSideBImageUrl(), form.sideBImage(), removeSideBImage));
        topicMapper.createTopic(topic);
        return TopicResponse.from(topic);
    }

    @Override
    @Transactional
    public void reject(long suggestionId, String reason) {
        TopicSuggestion suggestion = getSuggestion(suggestionId);
        review(suggestionId, SuggestionStatus.REJECTED, reason.strip());
        imageStorage.delete(suggestion.getSideAImageUrl());
        imageStorage.delete(suggestion.getSideBImageUrl());
    }

    private String finalImage(String suggested, MultipartFile uploaded, boolean remove) {
        String stored = imageStorage.store(uploaded);
        if (stored == null && !remove) {
            return suggested;
        }
        imageStorage.delete(suggested);
        return stored;
    }

    private TopicSuggestion getSuggestion(long suggestionId) {
        return suggestionMapper.getSuggestionById(suggestionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUGGESTION_NOT_FOUND));
    }

    // 두 관리자가 동시에 눌러도 한 번만 처리된다.
    private void review(long suggestionId, SuggestionStatus status, String rejectReason) {
        if (suggestionMapper.review(suggestionId, status, rejectReason) == 0) {
            throw new BusinessException(ErrorCode.SUGGESTION_ALREADY_REVIEWED);
        }
    }

    private void validateCategory(long categoryId) {
        categoryMapper.getCategoryById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}
