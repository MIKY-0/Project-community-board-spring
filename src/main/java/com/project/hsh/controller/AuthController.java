package com.project.hsh.controller;

import com.project.hsh.dto.req.LoginReqDto;
import com.project.hsh.dto.req.SignUpReqDto;
import com.project.hsh.dto.res.LoginResDto;
import com.project.hsh.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController     @RequestMapping("/auth")    @CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public void signUp(@RequestBody SignUpReqDto req) {
        authService.signUp(req);
    }

    @PostMapping("/login")
    public LoginResDto login(@RequestBody LoginReqDto req) {
        return authService.login(req);
    }
}
