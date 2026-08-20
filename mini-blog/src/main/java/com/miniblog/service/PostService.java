package com.miniblog.service;

import com.miniblog.dto.CreatePostRequest;
import com.miniblog.dto.PostResponse;
import com.miniblog.dto.UpdatePostRequest;
import com.miniblog.exception.ResourceNotFoundException;
import com.miniblog.model.Post;
import com.miniblog.model.User;
import com.miniblog.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;

    public PostService(PostRepository postRepository, UserService userService) {
        this.postRepository = postRepository;
        this.userService = userService;
    }

    @Transactional
    public PostResponse createPost(CreatePostRequest request) {
        User author = userService.findUserOrThrow(request.authorId());
        Post post = new Post(request.title(), request.content(), author);
        Post saved = postRepository.save(post);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        return toResponse(findPostOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getPostsByAuthor(Long authorId) {
        userService.findUserOrThrow(authorId);
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PostResponse updatePost(Long id, UpdatePostRequest request) {
        Post post = findPostOrThrow(id);
        post.setTitle(request.title());
        post.setContent(request.content());
        return toResponse(post);
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = findPostOrThrow(id);
        postRepository.delete(post);
    }

    private Post findPostOrThrow(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un post con id " + id));
    }

    private PostResponse toResponse(Post post) {
        User author = post.getAuthor();
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                author.getId(),
                author.getUsername()
        );
    }
}
