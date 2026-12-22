package com.ssafy.domain.argument.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArgumentSubmitRequest(@NotBlank @Size(max = 500) String content) {}
