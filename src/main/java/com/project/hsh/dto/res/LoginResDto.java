package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class LoginResDto {
    private String accessToken;
    private int userId;
    private String username;
    private String nickname;
}
