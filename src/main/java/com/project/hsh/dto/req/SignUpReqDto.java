package com.project.hsh.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class SignUpReqDto {
    private String nickname;
    private String username;
    private String email;
    private String password;
    private String passwordConfirm;
}
