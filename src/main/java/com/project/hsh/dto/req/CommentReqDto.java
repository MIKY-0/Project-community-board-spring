package com.project.hsh.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class CommentReqDto {
    private String content;
    private Integer parentId;
}
