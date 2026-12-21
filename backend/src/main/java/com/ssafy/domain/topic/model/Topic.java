package com.ssafy.domain.topic.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class Topic {
    private long id;
    private long categoryId;
    private String question;
    private String assumptions;
    private String sideALabel;
    private String sideBLabel;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}