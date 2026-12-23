package com.ssafy.domain.topic.controller;

import com.ssafy.domain.topic.dto.SuggestionRejectRequest;
import com.ssafy.domain.topic.dto.TopicForm;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.dto.TopicSuggestionResponse;
import com.ssafy.domain.topic.service.TopicService;
import com.ssafy.domain.topic.service.TopicSuggestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 관리자 전용. 권한은 SecurityConfig가 /api/admin/** 주소로 확인한다. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminTopicController {

    private final TopicService topicService;
    private final TopicSuggestionService suggestionService;

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public TopicResponse createTopic(@Valid @ModelAttribute TopicForm form) {
        return topicService.createTopic(form);
    }

    @PutMapping("/topics/{topicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateTopic(@PathVariable long topicId, @Valid @ModelAttribute TopicForm form,
                            @RequestParam(defaultValue = "false") boolean removeSideAImage,
                            @RequestParam(defaultValue = "false") boolean removeSideBImage) {
        topicService.updateTopic(topicId, form, removeSideAImage, removeSideBImage);
    }

    @DeleteMapping("/topics/{topicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopic(@PathVariable long topicId) {
        topicService.deleteTopic(topicId);
    }

    @GetMapping("/topic-suggestions")
    public List<TopicSuggestionResponse> getPendingSuggestions() {
        return suggestionService.getPendingSuggestions();
    }

    @PostMapping("/topic-suggestions/{suggestionId}/approve")
    public TopicResponse approve(@PathVariable long suggestionId, @Valid @ModelAttribute TopicForm form,
                                 @RequestParam(defaultValue = "false") boolean removeSideAImage,
                                 @RequestParam(defaultValue = "false") boolean removeSideBImage) {
        return suggestionService.approve(suggestionId, form, removeSideAImage, removeSideBImage);
    }

    @PostMapping("/topic-suggestions/{suggestionId}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@PathVariable long suggestionId, @Valid @RequestBody SuggestionRejectRequest request) {
        suggestionService.reject(suggestionId, request.reason());
    }
}
