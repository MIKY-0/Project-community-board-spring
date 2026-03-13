package com.project.hsh.controller;

import com.project.hsh.dto.req.PostCreateReqDto;
import com.project.hsh.dto.req.PostUpdateReqDto;
import com.project.hsh.dto.res.PostDetailResDto;
import com.project.hsh.dto.res.PostLikeResDto;
import com.project.hsh.dto.res.PostListResDto;
import com.project.hsh.service.PostService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController     @RequestMapping("/posts")    @CrossOrigin(origins = "http://localhost:5173")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {this.postService = postService;}

    // 게시글 목록.
    @GetMapping
    public PostListResDto getPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String field,
            @RequestParam(required = false) String keyword
    ) {return postService.getPosts(page , size , field , keyword);}

    // 게시글 작성. - C
    @PostMapping
    public PostDetailResDto createPost(@RequestBody PostCreateReqDto req , Authentication authentication) {
            int loginUserId = Integer.parseInt(authentication.getName());
            return postService.createPost(req , loginUserId);
         }

    // 게시글 상세. - R
    @GetMapping("/{postId}")
    public PostDetailResDto getPostDetail(@PathVariable int postId) { return postService.getPostDetail(postId); }

    // 게시글 수정. - U
    @PutMapping("/{postId}")
    public PostDetailResDto updatePost(@PathVariable int postId , @RequestBody PostUpdateReqDto req ,
                                       Authentication authentication) {
        int loginUserId = Integer.parseInt(authentication.getName());
        return postService.updatePost(postId , req , loginUserId);
    }

    // 게시글 삭제. - D
    @DeleteMapping("/{postId}")
    public void deletePost(@PathVariable int postId , Authentication authentication) {
        int loginUserId = Integer.parseInt(authentication.getName());
        postService.deletePost(postId , loginUserId);
    }


    // 좋아요.
    @PostMapping("/{postId}/like")
    public PostLikeResDto like(@PathVariable int postId , Authentication authentication) {
        int loginUserId = Integer.parseInt(authentication.getName());
        return postService.likePost(postId , loginUserId); }

    // 안좋아요.
    @DeleteMapping("/{postId}/like")
    public PostLikeResDto unlike(@PathVariable int postId , Authentication authentication) {
        int loginUserId = Integer.parseInt(authentication.getName());
        return postService.unlikePost(postId , loginUserId); }
}

