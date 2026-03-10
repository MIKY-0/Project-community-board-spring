package com.project.hsh.dto.param;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostCreateParamDto {
    private Integer postId;
    private Integer userId;
    private String title;
    private String content;
}
