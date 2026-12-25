package com.meetup.board.domain.post;

import com.meetup.board.common.exception.BusinessException;
import com.meetup.board.common.exception.ErrorCode;
import com.meetup.board.domain.post.dto.PostCreateRequest;
import com.meetup.board.domain.post.dto.PostResponse;
import com.meetup.board.domain.post.dto.PostSummaryResponse;
import com.meetup.board.domain.post.dto.PostUpdateRequest;
import com.meetup.board.domain.user.User;
import com.meetup.board.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudyPostService {

    private final StudyPostRepository studyPostRepository;
    private final UserRepository userRepository;

    @Transactional
    public Long create(Long authorId, PostCreateRequest request) {
        User author = userRepository.getReferenceById(authorId);

        StudyPost post = StudyPost.builder()
                .author(author)
                .title(request.title())
                .content(request.content())
                .category(request.category())
                .capacity(request.capacity())
                .deadline(request.deadline())
                .openChatUrl(request.openChatUrl())
                .build();

        return studyPostRepository.save(post).getId();
    }

    @Transactional(readOnly = true)
    public PostResponse getDetail(Long postId) {
        StudyPost post = findOrThrow(postId);
        return PostResponse.from(post);
    }

    @Transactional(readOnly = true)
    public Page<PostSummaryResponse> search(PostCategory category, PostStatus status, String keyword, Pageable pageable) {
        return studyPostRepository.search(category, status, keyword, pageable)
                .map(PostSummaryResponse::from);
    }

    // 마이페이지 - 내가 만든 모임
    @Transactional(readOnly = true)
    public Page<PostSummaryResponse> getMyPosts(Long authorId, Pageable pageable) {
        return studyPostRepository.findByAuthorId(authorId, pageable)
                .map(PostSummaryResponse::from);
    }

    @Transactional
    public void delete(Long postId, Long requesterId) {
        StudyPost post = findOrThrow(postId);
        if (!post.isAuthor(requesterId)) {
            throw new BusinessException(ErrorCode.POST_ACCESS_DENIED);
        }
        studyPostRepository.delete(post);
    }

    private StudyPost findOrThrow(Long postId) {
        return studyPostRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }

   //수정
   @Transactional
   public PostResponse update(Long postId, Long requesterId,
                              PostUpdateRequest request) {

       StudyPost post = findOrThrow(postId);

       if (!post.isAuthor(requesterId)) {
           throw new BusinessException(ErrorCode.POST_ACCESS_DENIED);
       }

       validateUpdateRequest(request, post);

       post.updatePost(
               request.title(),
               request.content(),
               request.category(),
               request.capacity(),
               request.deadline(),
               request.openChatUrl()
       );

       return PostResponse.from(post);
   }

   //비어있지 않은 것만 수정하는 검증 메서드
     private void validateUpdateRequest(
            PostUpdateRequest request, StudyPost post) {

        if (request.title() != null && request.title().isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_TITLE);
        }

        if (request.content() != null && request.content().isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_CONTENT);
        }

        if (request.capacity() != null
                && request.capacity() < post.getCurrentCount()) {
            throw new BusinessException(ErrorCode.INVALID_CAPACITY);
        }

        if (request.deadline() != null
                && request.deadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.INVALID_DEADLINE);
        }
    }
}
