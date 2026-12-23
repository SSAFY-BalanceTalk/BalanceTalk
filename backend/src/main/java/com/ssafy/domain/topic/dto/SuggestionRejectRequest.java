package com.ssafy.domain.topic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuggestionRejectRequest(
        @NotBlank(message = "거절 사유를 입력해 주세요.")
        @Size(max = 200, message = "거절 사유는 200자까지 입력할 수 있습니다.")
        String reason
) {
}
