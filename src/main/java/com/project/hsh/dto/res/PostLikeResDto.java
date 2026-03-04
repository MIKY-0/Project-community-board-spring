package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter     @AllArgsConstructor
public class PostLikeResDto {
    private boolean liked;
    private int likeCount;
}
