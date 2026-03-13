package com.project.hsh.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data   @AllArgsConstructor     @NoArgsConstructor
public class UserAuthDto {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String nickname;
    private boolean deleted;
}
