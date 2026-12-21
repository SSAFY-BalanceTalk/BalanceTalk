package com.ssafy.domain.topic.dto;

import com.ssafy.domain.topic.model.Category;

public record CategoryResponse(
        Long id,
        String name
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }

}