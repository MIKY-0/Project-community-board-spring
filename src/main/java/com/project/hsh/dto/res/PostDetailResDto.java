package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.List;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostDetailResDto {
    private List<PostAttachmentResDto> Attachments;
    private List<PostCommentResDto> comments;
    private int postId;
    private String title;
    private String nickname;
    private LocalDate createdAt;
    private LocalDate updatedAt;
    private int viewCount;
    private int likeCount;
    private int commentCount;
    private boolean isLiked;
    private String content;

}
