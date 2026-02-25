package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class PostAttachmentResDto {
    private int id;
    private String fileUrl;
    private String originalFileName;
    private int sortOrder;
}
