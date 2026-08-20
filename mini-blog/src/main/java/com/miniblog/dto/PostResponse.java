package com.miniblog.dto;

import java.time.LocalDateTime;

public record PostResponse(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        Long authorId,
        String authorUsername
) {
}
