package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostResDto {
    private int postId;
    private String title;
    private String nickname;
    private LocalDate createdAt;
    private int viewCount;
    private int likeCount;
    private int commentCount;

}
