package com.project.hsh.mapper;

import com.project.hsh.dto.param.PostCreateParamDto;
import com.project.hsh.dto.res.PostDetailResDto;
import com.project.hsh.dto.res.PostResDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {
    // 게시글 목록 조회.
    List<PostResDto> findPosts(
            @Param("field") String field , // 검색조건
            @Param("keyword") String keyword , // 검색조건
            @Param("offset") int offset , // 페이지네이션
            @Param("size") int size // 페이지네이션
    );

    // 검색된 모든 게시글 count.
    int countPosts(@Param("field") String field , @Param("keyword") String keyword);

    // 게시글 상세 조회.
    PostDetailResDto findPostDetailById(@Param("postId") int postId);

    // 조회수 증가.
    int increaseViewCount(@Param("postId") int postId);

    // 게시글 존재 여부 확인.
    int existsPostById(@Param("postId") int postId);

    // 게시글 작성.
    int insertPost(PostCreateParamDto dto);

    // 게시글 기본값 생성.
    int insertPostCalc(@Param("postId") int postId);

    // 게시글 수정.
    int updatePost(@Param("postId") int postId , @Param("title") String title , @Param("content") String content);

    // 게시글 삭제. sofrDelete이유 : 실수 삭제해도 복구가능 , DELETE 하게되면 댓글 , 첨부파일 , 좋아요 등 많은 데이터 처리를 해야하는데
    // softDelete는 안보이게만 하면됨.
    int softDeletePost(@Param("postId") int postId);

    // 해당 user가 해당 게시물에 좋아요 눌러놨었는지. -> 해당 user가 좋아요 2번이상 누르면 안되니까.
    int existsPostLike(@Param("postId") int postId , @Param("userId") int userId);

    // 해당 user가 해당 게시물 좋아요 누른 기록 저장. a유저가 b게시글 좋아요 눌렀다고 저장.
    int savePostLike(@Param("postId") int postId , @Param("userId") int userId);

    // 해당 user가 해당 게시물 좋아요 기록 취소. -> 좋아요 취소.
    int unsavePostLike(@Param("postId") int postId , @Param("userId") int userId);

    // 좋아요 증가.
    int increaseLikeCount(@Param("postId") int postId);

    // 좋아요 감소.
    int decreaseLikeCount(@Param("postId") int postId);

    // 현재 게시글의 좋아요 수 조회. Integer -> 해당 게시글이 없을시 null이니까 그것까지 허용하려고.
    Integer findLikeCountByPostId(@Param("postId") int postId);

    // 해당 user가 해당 게시글 작성자가 맞는지 비교.
    Integer findPostWriterUserId(@Param("postId") int postId);
}
