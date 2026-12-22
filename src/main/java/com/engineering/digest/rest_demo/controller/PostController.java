package com.engineering.digest.rest_demo.controller;

import com.engineering.digest.rest_demo.document.PostDocument;
import com.engineering.digest.rest_demo.model.Post;
import com.engineering.digest.rest_demo.services.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @PostMapping("/create-Posts")
    public Post createPost(@RequestParam int userId,
                           @RequestParam String title,
                           @RequestParam String content) {
        return postService.createPost(userId, title, content);
    }

    @GetMapping("/user/{userId}")
    public List<Post> getPostsByUser(@PathVariable int userId) {
        return postService.getPostsByUser(userId);
    }

    @GetMapping("/search")
    public ResponseEntity<List<PostDocument>> searchPosts(@RequestParam String q) {
        return ResponseEntity.ok(postService.searchPosts(q));
    }

    @GetMapping("/search/tag")
    public ResponseEntity<List<PostDocument>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(postService.searchByTag(tag));
    }
}
