package com.project.hsh.service;

import com.project.hsh.dto.req.CommentReqDto;
import com.project.hsh.dto.req.CommentUpdateReqDto;
import com.project.hsh.dto.res.PostCommentResDto;
import com.project.hsh.mapper.CommentMapper;
import com.project.hsh.mapper.PostMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CommentService {
    private final CommentMapper commentMapper;
    private final PostMapper postMapper;

    public CommentService(CommentMapper commentMapper, PostMapper postMapper) {
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
    }

    // 댓글조회. - R
    public List<PostCommentResDto> getComments(int postId) {
        if (postMapper.existsPostById(postId) == 0) throw new IllegalArgumentException("해당 게시글이 없습니다. ");
        return commentMapper.findCommentsByPostId(postId);
    }

    // 댓글추가.(댓글 , 대댓글) - C
    public PostCommentResDto addComment(int postId, CommentReqDto req , int loginUserId) {
        if(req == null) throw new IllegalArgumentException("요청 데이터가 없습니다." );

        String content = req.getContent() == null ? null : req.getContent().trim();
        Integer parentId =  req.getParentId();

        if (postMapper.existsPostById(postId) == 0) throw new IllegalArgumentException("해당 게시글이 없습니다. ");
        if (content == null || content.isEmpty()) throw new IllegalArgumentException("내용은 비어있을 수 없습니다. " );
        if (parentId != null) { // 대댓글추가 요청받았는데 parentId가 있는지 검증.
            int parentExists = commentMapper.existsParentComment(postId, parentId);
            if (parentExists == 0) throw new IllegalArgumentException("부모 댓글을 찾을 수 없습니다. " + parentId);
        }

        commentMapper.insertComment(postId, loginUserId, parentId, content);
        commentMapper.increaseCommentCount(postId);
        List<PostCommentResDto> comments = commentMapper.findCommentsByPostId(postId);

        return comments.get(0); // findCommentsByPostId에서 commentId를 내림차순 정렬했기 때문에 제일 최신인 0번째 댓글.
    }

    // 댓글 수정. - U
    public PostCommentResDto updateComment(int commentId , CommentUpdateReqDto req , int loginUserId) {
        if(req == null) throw new IllegalArgumentException("요청데이터가 없습니다. ");

        Integer writerUserId = commentMapper.findCommentWriterUserId(commentId);
        PostCommentResDto comment = commentMapper.findCommentById(commentId);
        String content = req.getContent() == null ? null : req.getContent().trim();

        if(commentMapper.existsCommentById(commentId) == 0) throw new IllegalArgumentException("수정할 댓글이 없습니다. ");
        if(writerUserId == null) throw new IllegalArgumentException("수정할 댓글이 없습니다. ");
        if(writerUserId != loginUserId) throw new IllegalArgumentException("본인이 작성한 댓글만 수정할 수 있습니다.");
        if(content == null || content.isEmpty()) throw new IllegalArgumentException("내용은 비어있을 수 없습니다.");
        if(comment.isDeleted()) throw new IllegalArgumentException("삭제된 댓글은 수정할 수 없습니다.");

        commentMapper.updateComment(commentId , content);

        return commentMapper.findCommentById(commentId);
    }

    // 댓글 삭제.(soft delete). 내용만 삭제. - D
    public void deleteComment(int commentId , int loginUserId) {
        if (commentMapper.existsCommentById(commentId) == 0)
            throw new IllegalArgumentException("삭제할 댓글이 없습니다. ");

        Integer writerUserId = commentMapper.findCommentWriterUserId(commentId);
        if(writerUserId == null) throw new IllegalArgumentException("삭제할 댓글이 없습니다. ");
        if(writerUserId != loginUserId) throw new IllegalArgumentException("본인이 작성한 댓글만 삭제할 수 있습니다.");

        // 요청받은 댓글을 가져와 comment에 담음. comment가 이미 삭제된 댓글이면 종료. 안정성을 위해 넣은 코드.
        // -> 삭제된 댓글인데 또 삭제요청 받으면 댓글수가 또 줄어듦. -> 오류.
        PostCommentResDto comment = commentMapper.findCommentById(commentId);
        if (comment.isDeleted()) return;

        commentMapper.softDeleteComment(commentId);
        commentMapper.decreaseCommentCount(comment.getPostId());
    }
}













