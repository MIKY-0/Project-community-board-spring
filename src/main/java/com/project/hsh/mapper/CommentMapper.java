package com.project.hsh.mapper;

import com.project.hsh.dto.res.PostCommentResDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {
    // 게시글의 댓글목록 조회.
    List<PostCommentResDto> findCommentsByPostId(@Param("postId") int postId);

    // 게시글의 댓글개수 조회.
    int countCommentsByPostId(@Param("postId") int postId);

    // 댓글 존재 여부 확인. -> 이상한 댓글id의 삭제 / 등록 요청을 받을때 거르기 위해.
    int existsCommentById(@Param("commentId") int commentId);

    // [부모 댓글 존재 여부 확인.] postId까지 확인하는 이유 : 이 댓글의 부모댓글이 해당 게시글이 맞는지 확인하려고.
    // 사용자가 이상한 요청 할 수 있음. -> ex) DB에는 1번게시글에 1,2번 댓글 / 2번게시글에 3,4번 댓글밖에 없음.
    // 사용자가 1번게시글에 3번댓글에다 대댓글 달겠다는 비정상적 요청을 보냄. -> postId를 확인 안할경우, 오류가 생김.
    // 그래서 postId까지 보는것. 물론 지금은 대댓글 등록 요청이 아닌 부모댓글 존재여부이지만 여기서 먼저 확인하면
    // 애초에 오류를 거를 수 있음. -> 그러면 비정상정 대댓글 등록 요청도 방지 가능.
    int existsParentComment(@Param("postId") int postId , @Param("parentId") int parentId);

    // 댓글 등록.
    int insertComment(@Param("postId") int postId , @Param("userId") int userId , @Param("parentId") Integer parentId ,
                      @Param("content") String content);

    // 댓글 수정. (넣을 계획 없었다가 게시판 완성도를 위해 추가.)
    int updateComment(@Param("commentId") int commentId , @Param("content" )String content);

    // 댓글 softDelete. -> 실수 삭제해도 복구가능 , DELETE 하게되면 댓글 , 첨부파일 , 좋아요 등 많은 데이터 처리를 해야하는데
    // softDelete는 안보이게만 하면됨.
    int softDeleteComment(@Param("commentId") int commentId);

    // 게시글 댓글 수 증가.
    int increaseCommentCount(@Param("postId") int postId);

    // 게시글 댓글 수 감소.
    int decreaseCommentCount(@Param("postId") int postId);

    // 댓글 단건 조회.
    PostCommentResDto findCommentById(@Param("commentId") int commentId);

    // 해당 user가 해당 댓글 작성자 맞는지 비교.
    Integer findCommentWriterUserId(@Param("commentId") int commentId);
}
