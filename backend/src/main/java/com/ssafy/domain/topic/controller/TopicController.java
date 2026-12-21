package com.ssafy.domain.topic.controller;

import com.ssafy.domain.topic.dto.CategoryResponse;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping("/categories")
    public List<CategoryResponse> getCategories() {
        return topicService.getCategories();
    }

    @GetMapping("/categories/{categoryId}/topics")
    public List<TopicResponse> getTopics(@PathVariable long categoryId) {
        return topicService.getTopicsByCategory(categoryId);
    }

    @GetMapping("/topics/{topicId}")
    public TopicResponse getTopic(@PathVariable long topicId) {
        return topicService.getTopic(topicId);
    }
}