package com.project.hsh.service;

import com.project.hsh.dto.param.PostCreateParamDto;
import com.project.hsh.dto.req.PostCreateReqDto;
import com.project.hsh.dto.req.PostUpdateReqDto;
import com.project.hsh.dto.res.*;
import com.project.hsh.mapper.PostMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class PostService {
    private final PostMapper postMapper;

    public PostService(PostMapper postMapper) { this.postMapper = postMapper; }

    // 게시글 작성. - C
// PostDetailResDto를 리턴하는 이유 : 필수는 아니지만 보통 게시글은 방금 내가 작성한 게시글이 잘 등록됐는지 확인하고싶다.
// ex) 좋아요수 , 첨부파일 , 조회수 , 제목 제대로 등록됐는지... 등 상세 정보를 보고싶어한다. -> 그래서 PostDetailResDto를 리턴.
// postId만 리턴해줘도되지만 그렇게 하면 프론트가 또 게시글 상세정보 API를 요청해야함. --> 2번 요청하게된다.
// -> 그래서 그냥 상세정보를 한꺼번에 리턴해줌.
    public PostDetailResDto createPost(PostCreateReqDto req , int loginUserId) {
        String title = (req == null) ? null : req.getTitle();
        String content = (req == null) ? null : req.getContent();

        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("제목은 비어있을 수 없습니다.");
        if (content == null || content.trim().isEmpty()) throw new IllegalArgumentException("내용은 비어있을 수 없습니다.");

        PostCreateParamDto dto = new PostCreateParamDto();
        dto.setUserId(loginUserId);
        dto.setTitle(title.trim());
        dto.setContent(content.trim());

        postMapper.insertPost(dto);
        postMapper.insertPostCalc(dto.getPostId());

        return postMapper.findPostDetailById(dto.getPostId());
    }

    // 목록 조회. - R
    public PostListResDto getPosts(int page, int size, String field, String keyword) {
        int safeSize = Math.max(size, 1); // size는 무조건 양수가 됨.
        String safeField = (field == null || field.isBlank()) ? "title" : field;
        String safeKeyword = (keyword == null) ? "" : keyword.trim();

        int totalItems = postMapper.countPosts(safeField, safeKeyword); // 검색결과 게시글 수.
        int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) safeSize));
        int safePage = Math.min(Math.max(page, 1), totalPages); // safepage는 무조건 양수가 됨.
        int offset = (safePage - 1) * safeSize;

        List<PostResDto> pageItems = postMapper.findPosts(safeField, safeKeyword, offset, safeSize);
        return new PostListResDto(pageItems, safePage, safeSize, totalPages, totalItems);
    }

    // 상세조회. - R
    public PostDetailResDto getPostDetail(int postId) {
        postMapper.increaseViewCount(postId); // 조회수 증가 후 게시글 상세 조회.
        PostDetailResDto dto = postMapper.findPostDetailById(postId);

        if (dto == null) throw new IllegalArgumentException("해당 게시글이 없습니다.");

        // 현재 로그인한 user가 해당 게시글에 좋아요 눌렀으면 true. 여기선 임시로 userId = 1.
        dto.setLiked(false);
        dto.setAttachments(List.of());
        dto.setComments(List.of());

        return dto;
    }

    // 게시글 수정. - U
    public PostDetailResDto updatePost(int postId, PostUpdateReqDto req , int loginUserId) {
        if(req == null) throw new IllegalArgumentException("요청 데이터가 없습니다.");

        String title = req.getTitle() == null ? null : req.getTitle().trim();
        String content = req.getContent() == null ? null : req.getContent().trim();

        if(postMapper.existsPostById(postId) == 0) throw new IllegalArgumentException("수정할 게시글이 없습니다. ");
        if(title == null || title.isEmpty()) throw new IllegalArgumentException("제목은 비어있을 수 없습니다. ");
        if(content == null || content.isEmpty()) throw new IllegalArgumentException("내용은 비어있을 수 없습니다. ");

        Integer writerUserId = postMapper.findPostWriterUserId(postId);
        if(writerUserId == null) throw new IllegalArgumentException("수정할 게시글이 없습니다.");
        if(writerUserId != loginUserId) throw new IllegalArgumentException("본인이 작성한 게시글만 수정할 수 있습니다.");

        postMapper.updatePost(postId , title , content); // 수정된 게시글로 update.
        PostDetailResDto dto = postMapper.findPostDetailById(postId); // update한 게시글 가져오기.
        boolean liked = postMapper.existsPostLike(postId , loginUserId) > 0; // 현재 로그인한 user가 이 게시글에 좋아요 누름? 확인.
        dto.setLiked(liked);
        dto.setAttachments(List.of());
        dto.setComments(List.of());

        return dto;
    }

    // 게시글 삭제 - D
    public void deletePost(int postId , int loginUserId) {
       if(postMapper.existsPostById(postId) == 0) throw new IllegalArgumentException("삭제할 게시글이 없습니다. ");

       Integer writerUserId = postMapper.findPostWriterUserId(postId);
       if(writerUserId == null) throw new IllegalArgumentException("삭제할 게시글이 없습니다. ");
       if(writerUserId != loginUserId) throw new IllegalArgumentException("본인이 작성한 게시글만 삭제할 수 있습니다.");
       postMapper.softDeletePost(postId);
    }

    // 좋아요.
    public PostLikeResDto likePost(int postId , int loginUserId) {
        PostDetailResDto post = postMapper.findPostDetailById(postId);
        int exists = postMapper.existsPostLike(postId, loginUserId); // 현재 로그인 user가 좋아요 안누른상태면 exists는 0.

        if (post == null) throw new IllegalArgumentException("좋아요할 게시글이 없습니다. ");
        if (exists == 0) { // 현재 로그인 user가 해당 게시물 좋아요 안눌렀으면.
            postMapper.savePostLike(postId, loginUserId);
            postMapper.increaseLikeCount(postId);
        }

        Integer likeCount = postMapper.findLikeCountByPostId(postId);
        return new PostLikeResDto(true, likeCount == null ? 0 : likeCount);
    }

    // 안좋아요.
    public PostLikeResDto unlikePost(int postId , int loginUserId) {
        PostDetailResDto post = postMapper.findPostDetailById(postId);
        int exists = postMapper.existsPostLike(postId, loginUserId); // 현재 로그인 user가 좋아요 누른상태면 exists는 0보다 큼.

        if (post == null) throw new IllegalArgumentException("좋아요 취소할 게시글이 없습니다. ");
        if (exists > 0) { // 현재 로그인 user가 해당 게시물 좋아요 누른상태면.
            postMapper.unsavePostLike(postId, loginUserId);
            postMapper.decreaseLikeCount(postId);
        }

        Integer likeCount = postMapper.findLikeCountByPostId(postId);
        return new PostLikeResDto(false, likeCount == null ? 0 : likeCount);
    }
}
