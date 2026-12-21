package com.ssafy.domain.topic.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class Category {
    private long id;
    private String name;
    private int displayOrder;
    private LocalDateTime createdAt;
}