package com.miniblog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePostRequest(
        @NotBlank @Size(min = 1, max = 200) String title,
        @NotBlank String content
) {
}
