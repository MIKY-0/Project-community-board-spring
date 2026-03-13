package com.project.hsh.service;

import com.project.hsh.Jwt.JwtUtil;
import com.project.hsh.dto.req.LoginReqDto;
import com.project.hsh.dto.req.SignUpReqDto;
import com.project.hsh.dto.res.LoginResDto;
import com.project.hsh.dto.res.UserAuthDto;
import com.project.hsh.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service    @RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtUtil jwtUtil;

    // 회원가입.
    public void signUp(SignUpReqDto req) {
        if(req == null) throw new IllegalArgumentException("요청 데이터가 없습니다.");

        String nickname = req.getNickname() == null ? null : req.getNickname().trim();
        String username = req.getUsername() == null ? null : req.getUsername().trim();
        String email = req.getEmail() == null ? null : req.getEmail().trim();
        String password = req.getPassword() == null ? null : req.getPassword().trim();
        String passwordConfirm = req.getPasswordConfirm() == null ? null : req.getPasswordConfirm().trim();

        if(nickname == null || nickname.isEmpty()) throw new IllegalArgumentException("닉네임을 입력하세요.");
        if(username == null || username.isEmpty()) throw new IllegalArgumentException("아이디를 입력하세요.");
        if(email == null || email.isEmpty()) throw new IllegalArgumentException("이메일을 입력하세요.");
        if(password == null || password.isEmpty()) throw new IllegalArgumentException("비밀번호를 입력하세요.");
        if(passwordConfirm == null || passwordConfirm.isEmpty()) throw new IllegalArgumentException("비밀번호를 다시 입력하세요.");
        if(!password.equals(passwordConfirm)) throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        if(userMapper.existsUsername(username) > 0) throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        if(userMapper.existsNickname(nickname) > 0) throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        if(userMapper.existsEmail(email) > 0) throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");


        // 비밀번호 암호화.
        String passwordHash = bCryptPasswordEncoder.encode(password);
        userMapper.insertUser(username , email , passwordHash , nickname);
    }

    // 로그인.
    public LoginResDto login(LoginReqDto req) {
        if(req == null) throw new IllegalArgumentException("요청 데이터가 없습니다.");

        String username = req.getUsername() == null ? null : req.getUsername().trim();
        String password = req.getPassword() == null ? null : req.getPassword().trim();

        if(username == null || username.isEmpty()) throw new IllegalArgumentException("아이디를 입력하세요.");
        if(password == null || password.isEmpty()) throw new IllegalArgumentException(("비밀번호를 입력하세요."));
        UserAuthDto user = userMapper.findUserByUsername(username);
        if(user == null) throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");
        boolean matches = bCryptPasswordEncoder.matches(password , user.getPasswordHash());
        if(!matches) throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");

        String accessToken = jwtUtil.generateAccessToken(String.valueOf(user.getId()) ,
                Map.of("username" , user.getUsername()));

        return new LoginResDto(accessToken , user.getId() , user.getUsername() , user.getNickname());
    }
}
