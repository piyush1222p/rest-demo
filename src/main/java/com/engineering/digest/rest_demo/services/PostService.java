package com.engineering.digest.rest_demo.services;

import com.engineering.digest.rest_demo.document.PostDocument;
import com.engineering.digest.rest_demo.exception.ResourceNotFoundException;
import com.engineering.digest.rest_demo.model.Post;
import com.engineering.digest.rest_demo.model.Tag;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.repository.PostRepository;
import com.engineering.digest.rest_demo.search.PostSearchRepository;
import com.engineering.digest.rest_demo.repository.UserJPARepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final UserJPARepository userRepository;
    @Autowired(required = false)
    private PostSearchRepository postSearchRepository;

    public Post createPost(int userId, String title, String content) {
        log.info("Creating post for userId: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setUser(user);
        Post saved = postRepository.save(post);

        PostDocument postDocument = PostDocument.builder()
                .id(String.valueOf(saved.getId()))
                .title(saved.getTitle())
                .content(saved.getContent())
                .authorName(saved.getUser() != null ? saved.getUser().getName() : null)
                .tags(saved.getTags() != null ? saved.getTags().stream().map(Tag::getName).toList(): null)
                .createAt(saved.getCreatedAt())
                .build();
        if (postSearchRepository != null) {
            postSearchRepository.save(postDocument);
        }
        log.info("Post indexed with elastic search id {}", postDocument.getId());
        return saved;
    }

    public List<PostDocument> searchPosts(String query){
        if (postSearchRepository == null) {
            return List.of();
        }
        return postSearchRepository.findByTitleOrContent(query, query);
    }

    public List<PostDocument> searchByTag(String tags) {
        if (postSearchRepository == null) {
            return List.of();
        }
        return postSearchRepository.findByTags(tags);
    }

    public List<Post> getPostsByUser(int userId) {
        log.info("Fetching posts for userId: {}", userId);
        return postRepository.findByUserId(userId);
    }
}
