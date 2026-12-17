package com.engineering.digest.rest_demo.services;

import com.engineering.digest.rest_demo.exception.ResourceNotFoundException;
import com.engineering.digest.rest_demo.model.Post;
import com.engineering.digest.rest_demo.model.Tag;
import com.engineering.digest.rest_demo.repository.PostRepository;
import com.engineering.digest.rest_demo.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TagService {
    private final TagRepository tagRepository;
    private final PostRepository postRepository;

    public Post addTagsToPost(int postId, List<String> tagNames) {
        log.info("Adding tags to postId: {}", postId);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        for (String tagName : tagNames) {
            Tag tag = tagRepository.findByName(tagName)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setName(tagName);
                        return tagRepository.save(newTag);
                    });
            post.getTags().add(tag);
        }
        return postRepository.save(post);
    }
}
