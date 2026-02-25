package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostCommentResDto {
    private int commentId;
    private int parentId;
    private String nickname;
    private LocalDate createdAt;
    private String content;
    private boolean isDeleted;

}
