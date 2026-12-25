package com.meetup.board.domain.post;

import com.meetup.board.domain.post.dto.PostCreateRequest;
import com.meetup.board.domain.post.dto.PostResponse;
import com.meetup.board.domain.post.dto.PostSummaryResponse;
import com.meetup.board.domain.post.dto.PostUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class StudyPostController {

    private final StudyPostService studyPostService;

    @PostMapping
    public ResponseEntity<Long> create(@AuthenticationPrincipal Long userId, @Valid @RequestBody PostCreateRequest request) {
        return ResponseEntity.ok(studyPostService.create(userId, request));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getDetail(@PathVariable Long postId) {
        return ResponseEntity.ok(studyPostService.getDetail(postId));
    }

    @GetMapping
    public ResponseEntity<Page<PostSummaryResponse>> search(
            @RequestParam(required = false) PostCategory category,
            @RequestParam(required = false) PostStatus status,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        return ResponseEntity.ok(studyPostService.search(category, status, keyword, pageable));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Long userId, @PathVariable Long postId) {
        studyPostService.delete(postId, userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{postId}")
    public ResponseEntity<PostResponse> update(@PathVariable Long postId,
                                               @AuthenticationPrincipal Long requesterId,
                                               @RequestBody PostUpdateRequest request
    ) {
        return ResponseEntity.ok(
                studyPostService.update(postId, requesterId, request)
        );
    }
}