package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostCommentResDto {
    private int commentId;
    private int postId;
    private int userId;
    private Integer parentId; // parentId는 null이 허용되야하기 때문에 Integer.
    private String nickname;
    private LocalDate createdAt;
    private String content;
    private boolean deleted;
}
