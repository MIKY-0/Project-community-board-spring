package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostListResDto {
    private List<PostResDto> posts;
    private int page;
    private int pageSize;
    private int totalPages;
    private int totalPosts;

}
