package com.project.hsh.service;

import com.project.hsh.dto.req.CommentReqDto;
import com.project.hsh.dto.res.PostCommentResDto;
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
    private final Map<Integer, List<PostCommentResDto>> store = new ConcurrentHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(1000);

    public CommentService() {
        List<PostCommentResDto> init = new ArrayList<>();
        init.add(new PostCommentResDto(1, null, "카리나", LocalDate.parse("2025-04-01"), "1빠. 댓글 고정좀", false));
        init.add(new PostCommentResDto(2, 1, "유나", LocalDate.parse("2025-04-01"), "ㄹㅇ ㅋㅋ", false));
        init.add(new PostCommentResDto(3, null, "설윤", LocalDate.parse("2025-04-02"), "", true));
        store.put(1, init);
        seq.set(1000);
    }

    // 댓글조회.
    public List<PostCommentResDto> getComments(int postId) {
        List<PostCommentResDto> list = store.getOrDefault(postId, new ArrayList<>()); // 복사본 생성.
        // 최신 정렬.
        list.sort((a, b) -> Integer.compare(b.getCommentId(), a.getCommentId()));
        return new ArrayList<>(list);
    }

    // 댓글추가.(댓글 , 대댓글)
    public PostCommentResDto addComment(int postId, CommentReqDto req) {
        String content = (req == null) ? null : req.getContent();
        Integer parentId = (req == null) ? null : req.getParentId();

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("내용은 비어있을 수 없습니다.");
        }
        if (parentId != null) { // 대댓글이 존재한다면
// store에서 postId의 댓글 가져와서 매칭되는 댓글 리스트 가져옴. postId 없으면 빈 리스트 반환. -> 빈 리스트 반환안하면 null을 반환하는데 stream에서 null은 못받음.
            boolean hasParent = store.getOrDefault(postId, List.of())
                    .stream() // for문처럼 위에서 가져온 댓글리스트들을 하나씩 검사.

// commentId == parentId 가 맞으면 true , 아니면 false. 댓글 , 대댓글 둘다 commentId로 처리하기 때문에 commentId == parentId가 아니라면 false.
                    .anyMatch(c -> c.getCommentId() == parentId);
            if (!hasParent) { // 대댓글은 있는데 그 부모댓글이 없다면 예외처리.
                throw new IllegalArgumentException("부모 댓글이 존재하지 않습니다. " + parentId);
            }
        }
        int newId = seq.incrementAndGet(); // newId autoincrement.
        PostCommentResDto newComment = new PostCommentResDto(newId , parentId , "유저" , LocalDate.now()
                , content.trim() , false);

        // store에 postId 있으면 기존 리스트 반환 , 없으면 그 postId와 새 댓글리스트 생성 후 store에 주입 후 newComment를 댓글리스트에 추가.
        store.computeIfAbsent(postId , k -> new ArrayList<>()).add(newComment);
        return newComment;
    }

    // 댓글 삭제.(soft delete). 내용만 삭제.
    public void deleteComment(int commentId) {
        // 일단 mock데이터니까 모든 게시글의 댓글 목록 찾아서 삭제.
        for(Map.Entry<Integer , List<PostCommentResDto>> entry : store.entrySet()) { // store에 있는 키,값 전부 추출.
            List<PostCommentResDto> list = entry.getValue(); // 현재 내가 들어가있는 게시글(ex. 5번게시글)의 댓글 리스트를 list에 저장.
            for(int i = 0; i < list.size(); i++) {
                PostCommentResDto pc = list.get(i);
                if(pc.getCommentId() == commentId) { // delete요청받은 commentId와 entry에 저장된 comment들이 같다면.
                    PostCommentResDto deletedComment = new PostCommentResDto(
                    pc.getCommentId() , pc.getParentId() , pc.getNickname() , pc.getCreatedAt() ,
                    "" , true);
                    list.set(i , deletedComment);
                    return;
                }
            }
        }
        throw new NoSuchElementException("삭제시킬 댓글을 찾을 수 없습니다. " + commentId);
    }
}













