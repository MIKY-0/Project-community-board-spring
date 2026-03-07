package com.project.hsh.service;

import com.project.hsh.dto.req.PostCreateReqDto;
import com.project.hsh.dto.req.PostUpdateReqDto;
import com.project.hsh.dto.res.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class PostService {
    private final Map<Integer , Boolean> likeMap = new HashMap<>();
    private final Map<Integer , Integer> likeCountMap = new HashMap<>();
    private final Map<Integer , PostResDto> postMap = new HashMap<>();
    private final Map<Integer , String> contentMap = new HashMap<>();
    private final List<PostResDto> posts = new ArrayList<>();
    private final AtomicInteger postSeq = new AtomicInteger(8);

    public PostService() {
        posts.add(new PostResDto(1 , "럭키비키" , "장원영" , LocalDate.parse("2025-03-31") , 165 , 12 , 3));
        posts.add(new PostResDto(2 , "도와주세요" , "카리나" , LocalDate.parse("2025-03-23") , 68 , 5 , 0));
        posts.add(new PostResDto(3 , "잘 모르겠어요" , "유나" , LocalDate.parse("2025-03-20") , 69 , 2 , 1));
        posts.add(new PostResDto(4 , "프로젝트 뭐하지" , "설윤" , LocalDate.parse("2025-03-16") , 40 , 1 , 0));
        posts.add(new PostResDto(5 , "럭키비키2" , "장원영" , LocalDate.parse("2025-03-31") , 165 , 12 , 3));
        posts.add(new PostResDto(6 , "도와주세요2" , "카리나" , LocalDate.parse("2025-03-23") , 68 , 5 , 0));
        posts.add(new PostResDto(7 , "잘 모르겠어요2" , "유나" , LocalDate.parse("2025-03-20") , 69 , 2 , 1));
        posts.add(new PostResDto(8 , "프로젝트 뭐하지2" , "설윤" , LocalDate.parse("2025-03-16") , 40 , 1 , 0));

        for(PostResDto p : posts) postMap.put(p.getPostId() , p);
    }

    private int getLikeCount(int postId) { // 이 게시물의 좋아요수 가져옴.
        // 이미 저장된 likeCount 있으면 그 값 사용해서 바로 반환.
        if(likeCountMap.containsKey(postId)) return likeCountMap.get(postId);

        // 초기 좋아요수는 목록 데이터에서 꺼내오고 없는 게시글이라면 좋아요 0개.
        PostResDto p = postMap.get(postId);
        int init = (p != null) ? p.getLikeCount() : 0;
        // 목록에도 없는 글이면 일단 0.
        likeCountMap.put(postId , init);
        return init;
    }

    // 게시글 작성. - C
    public PostDetailResDto createPost(PostCreateReqDto req) {
        String title = (req == null) ? null : req.getTitle();
        String content = (req == null) ? null : req.getContent();
        int newId = postSeq.incrementAndGet(); // 9(postSeq)부터 자동증가.

        if(title == null || title.trim().isEmpty()) throw new IllegalArgumentException("제목은 비어있을 수 없습니다.");
        if(content == null || content.trim().isEmpty()) throw new IllegalArgumentException("내용은 비어있을 수 없습니다.");

        PostResDto newPost = new PostResDto( newId , title.trim() , "유저" , LocalDate.now() ,
                0 , 0 , 0 );

        posts.add(newPost);
        postMap.put(newId , newPost);
        likeMap.put(newId , false);
        likeCountMap.put(newId , 0);
        contentMap.put(newId , content.trim());

        return new PostDetailResDto( newId , title.trim() , "유저" ,
                LocalDate.now() , null , 0 , 0 , 0 , false ,
                content.trim() , List.of() , List.of() );
    }

    // 목록 조회. - R
    public PostListResDto getPosts(int page , int size , String field , String keyword){
        List<PostResDto> result = new ArrayList<>(posts);
        // 게시글 최신순 정렬.
        result.sort( (a , b) -> Integer.compare(b.getPostId() , a.getPostId()));

        if(keyword != null && !keyword.trim().isEmpty()) {
            String k = keyword.trim();
            result.removeIf( p -> { // 조건에 맞다면(true) 제거. -> 만약 result에 복사 안했다면 원본을 손상시킴. -> 그러므로 복사해줌.
                if ("author".equals(field)) return !p.getNickname().contains(k); // 검색창이 author일때 키워드를 포함하지 않다면 그 게시물은 삭제.
                return !p.getTitle().contains(k); // 검색창이 author가 아니라 title일때 키워드를 포함하지 않다면 그 게시물 삭제.
            });
        } // --> 검색조회 후 남은 결과들이 result에 담김.

        // 페이지 계산.
        int totalItems = result.size(); // result의 크기.
        int totalPages = Math.max(1 , (int)Math.ceil(totalItems / (double)size)); // totalPage는 최소 1 , result 크기 / size(10) 한 후 올림.
        int safePage = Math.min(Math.max(page , 1) , totalPages); // page가 1보다 작으면 1로 바꿈. 최소 1 , 최대 totalPages.
        int startIndex = (safePage - 1) * size; // 몇번 인덱스부터 가져올지 정함. ex) 6페이지중 4페이지를 보고싶으면 safePage는 4. startIndex는 30번 게시글 부터.
        int endIndex = Math.min(startIndex + size , totalItems); // 몇번 인덱스까지 가져올지 정함 , 배열범위를 넘으면 안되니까 Math.min을 사용해 안전장치.

        // 현재 페이지에 보여줄 게시글 목록.
        List<PostResDto> pageItems = startIndex >= totalItems ? List.of() : result.subList(startIndex, endIndex);
        return new PostListResDto(pageItems , safePage , size , totalPages , totalItems);
    }

    // 상세조회. - R 일단 지금은 이해를 위해 하드코딩했음.(임시 구현코드) --> 나중에 바꿀것!!
    public PostDetailResDto getPostDetail(int postId) {
        PostDetailResDto dto;
        if(postId == 1) { // 1번게시글은 모든 데이터 적용.
            dto = new PostDetailResDto(1, "럭키비키", "장원영", LocalDate.parse("2025-03-31"), LocalDate.parse("2025-04-01"),
                    165, 12, 3, false, "게시글 본문. 프로젝트 럭키비키",
                    List.of(new PostAttachmentResDto(1, "https://example.com/files/sample1.png", "sample1.png", 1)),
                    List.of(
                            new PostCommentResDto(1, null, "카리나", LocalDate.parse("2025-04-01"), "1빠. 댓글고정좀", false),
                            new PostCommentResDto(2, 1, "유나", LocalDate.parse("2025-04-01"), "ㄹㅇㅋㅋ", false),
                            new PostCommentResDto(3, null, "설윤", LocalDate.parse("2025-04-02"), "", true)
                    )
            );
        } else if(postMap.containsKey(postId)) { // 2 ~ n번글은 일단 제목,작성자,초기 좋아요수 적용.
            PostResDto p = postMap.get(postId);
            int newView = p.getViewCount() + 1; // 조회수 증가.

            for(PostResDto post : posts) { // posts리스트에서 조회수 업데이트.
                if(post.getPostId() == postId) {
                    post.setViewCount(newView);
                    break;
                }
            }

            // postMap에서도 조회수 업데이트.
            PostResDto updated = new PostResDto(p.getPostId() , p.getTitle() , p.getNickname() ,
                    p.getCreatedAt() , newView , getLikeCount(postId) , p.getCommentCount());
            postMap.put(postId , updated);

            dto = new PostDetailResDto(
                    p.getPostId() , p.getTitle() , p.getNickname() , p.getCreatedAt() , null ,
                    p.getViewCount() , p.getLikeCount() , p.getCommentCount() , false ,
                    contentMap.getOrDefault(postId , "") , List.of() , List.of()
            );
        } else {
            dto = new PostDetailResDto(postId , "없는글" , "알수없음" , null , null , 0 , 0 , 0 , false ,
                    "해당 게시글을 찾을 수 없습니다." , List.of() , List.of());
            return dto;
        }
        boolean liked = likeMap.getOrDefault(postId , false);
        int count = getLikeCount(postId);
        dto.setLiked(liked);
        dto.setLikeCount(count);

        return dto;
    }

    // 게시글 수정. - U
    public PostDetailResDto updatePost(int postId , PostUpdateReqDto req) {
        PostResDto prevPost = postMap.get(postId);
        String title = (req == null) ? null : req.getTitle();
        String content = (req == null) ? null : req.getContent();

        if(prevPost == null) throw new IllegalArgumentException("수정할 게시글이 없습니다. " + postId);
        if(title == null || title.trim().isEmpty()) throw new IllegalArgumentException(("제목은 비어있을 수 없습니다."));
        if(content == null || content.trim().isEmpty()) throw new IllegalArgumentException(("내용은 비어있을 수 없습니다."));

        PostResDto updatedPost = new PostResDto(prevPost.getPostId() , title.trim() ,
                prevPost.getNickname() , prevPost.getCreatedAt() , prevPost.getViewCount() ,
                getLikeCount(postId) , prevPost.getCommentCount());

        for( int i = 0; i < posts.size(); i++) { // 게시글 전체 순회하면서 수정하려는 게시글 찾은 후 posts리스트 수정.
            if(posts.get(i).getPostId() == postId) {
                posts.set(i , updatedPost);
                break;
            }
        }

        postMap.put(postId , updatedPost); // postMap도 수정.
        contentMap.put(postId , content.trim());

        return new PostDetailResDto(updatedPost.getPostId() , updatedPost.getTitle() ,
                updatedPost.getNickname() , updatedPost.getCreatedAt() , LocalDate.now() ,
                updatedPost.getViewCount() , getLikeCount(postId) , updatedPost.getCommentCount() ,
                likeMap.getOrDefault(postId , false) , content.trim() , List.of() , List.of());
    }

    // 게시글 삭제 - D
    public void deletePost(int postId) {
        PostResDto post = postMap.get(postId);
        if(post == null) throw new IllegalArgumentException("삭제할 게시글이 없습니다. " + postId);

        // 게시글 제거.(list , Map에서)
        posts.removeIf( p -> p.getPostId() == postId); // p.getPostId == postId 이면 제거.
        // -> posts리스트에 있는 게시글과 delete요청받은 게시글 id가 같으면 제거.
        postMap.remove(postId);

        // 게시글 내용 제거.
        contentMap.remove(postId);

        // 게시글 좋아요 제거.
        likeMap.remove(postId);
        likeCountMap.remove(postId);
    }

    // 좋아요.
    public PostLikeResDto likePost(int postId) {
        likeMap.put(postId , true);
        int count = getLikeCount(postId) + 1;
        likeCountMap.put(postId , count);

        // 게시글 목록에서도 좋아요 증가.
        for(PostResDto p : posts) {
            if(p.getPostId() == postId) {
                p.setLikeCount(count);
                break;
            }
        }
        return new PostLikeResDto(true , count);
    }

    // 안좋아요.
    public PostLikeResDto unlikePost(int postId) {
        likeMap.put(postId , false);
        int count = Math.max(0 , getLikeCount(postId) - 1);
        likeCountMap.put(postId , count);

        for(PostResDto p : posts) {
            if(p.getPostId() == postId) {
                p.setLikeCount(count);
                break;
            }
        }
        return new PostLikeResDto(false , count);
    }
}
