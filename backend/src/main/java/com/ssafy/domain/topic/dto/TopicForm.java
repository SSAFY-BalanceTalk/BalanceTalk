package com.ssafy.domain.topic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/** 주제 추가, 제안, 승인에 함께 쓰는 입력값 (multipart/form-data). 이미지는 없어도 된다. */
public record TopicForm(
        @NotNull(message = "카테고리를 선택해 주세요.")
        Long categoryId,

        @NotBlank(message = "질문을 입력해 주세요.")
        @Size(max = 100, message = "질문은 100자까지 입력할 수 있습니다.")
        String question,

        @Size(max = 500, message = "전제는 500자까지 입력할 수 있습니다.")
        String assumptions,

        @NotBlank(message = "A 입장을 입력해 주세요.")
        @Size(max = 50, message = "A 입장은 50자까지 입력할 수 있습니다.")
        String sideALabel,

        @NotBlank(message = "B 입장을 입력해 주세요.")
        @Size(max = 50, message = "B 입장은 50자까지 입력할 수 있습니다.")
        String sideBLabel,

        MultipartFile sideAImage,
        MultipartFile sideBImage
) {
    // 길이 검사 전에 앞뒤 공백을 제거한다. 전제는 비어 있으면 저장하지 않는다.
    public TopicForm {
        question = strip(question);
        assumptions = strip(assumptions);
        assumptions = assumptions == null || assumptions.isEmpty() ? null : assumptions;
        sideALabel = strip(sideALabel);
        sideBLabel = strip(sideBLabel);
    }

    private static String strip(String value) {
        return value == null ? null : value.strip();
    }
}
