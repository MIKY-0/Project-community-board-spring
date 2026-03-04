package com.project.hsh.controller;

import com.project.hsh.dto.req.CommentReqDto;
import com.project.hsh.dto.res.PostCommentResDto;
import com.project.hsh.service.CommentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController     @RequestMapping     @CrossOrigin(origins = "http://localhost:5173")
public class CommentController {
    private final CommentService commentService;
    public CommentController(CommentService commentService) {this.commentService = commentService;}

    // 댓글조회.
    @GetMapping("/posts/{postId}/comments")
    public List<PostCommentResDto> getComments(@PathVariable int postId) {return commentService.getComments(postId);}

    // 댓글추가.
    @PostMapping("/posts/{postId}/comments")
    public PostCommentResDto addComment(@PathVariable int postId , @RequestBody CommentReqDto req) {
        return commentService.addComment(postId , req);
    }

    // 댓글삭제.
    @DeleteMapping("/comments/{commentId}")
    public void deleteComment(@PathVariable int commentId) {commentService.deleteComment(commentId);}

}
