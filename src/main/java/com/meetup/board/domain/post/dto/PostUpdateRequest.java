package com.meetup.board.domain.post.dto;

import com.meetup.board.domain.post.PostCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PostUpdateRequest(
        @Size(min = 5, max = 50)
        String title,

        @Size(min = 10, max = 1000)
        String content,

        PostCategory category,

        @Min(1)
        @Max(6)
        Integer capacity,

        @Future
        LocalDateTime deadline,

        String openChatUrl
    ) {
}
