package com.ssafy.domain.topic.controller;

import com.ssafy.domain.topic.dto.TopicForm;
import com.ssafy.domain.topic.dto.TopicSuggestionResponse;
import com.ssafy.domain.topic.service.TopicSuggestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/topic-suggestions")
@RequiredArgsConstructor
public class TopicSuggestionController {

    private final TopicSuggestionService suggestionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void suggest(@AuthenticationPrincipal long userId, @Valid @ModelAttribute TopicForm form) {
        suggestionService.suggest(userId, form);
    }

    @GetMapping("/me")
    public List<TopicSuggestionResponse> getMySuggestions(@AuthenticationPrincipal long userId) {
        return suggestionService.getMySuggestions(userId);
    }
}
