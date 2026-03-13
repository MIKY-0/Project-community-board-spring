package com.project.hsh.Jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request ,
                                    HttpServletResponse response ,
                                    FilterChain filterChain) throws ServletException , IOException {

        // CORS preflight 요청은 그냥 통과.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        // Bearer 토큰 없으면 그냥 다음 필터로 넘김.
        // permitAll 경로면 그대로 통과.
        // 인증 필요한 경로면 나중에 EntryPoint가 401 처리.
        if (!jwtUtil.isBearer(authHeader)) {
            filterChain.doFilter(request , response);
            return;
        }

        String token = jwtUtil.removeBearer(authHeader);

        try {
            Claims claims = jwtUtil.getClaims(token);

            String type = claims.get("type" , String.class);
            if (!"ACCESS".equals(type)) {
                throw new JwtException("액세스 토큰이 아닙니다.");
            }

            String userId = claims.getSubject();

            // 지금은 관리자 권한 안 쓸 거라 ROLE_USER 고정으로 둬도 됨.
            List<SimpleGrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority("ROLE_USER"));

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId , null , authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("context auth = " + SecurityContextHolder.getContext().getAuthentication()); //?

        } catch (JwtException e) {
            request.setAttribute("exception" , e);
        }

        filterChain.doFilter(request , response);
    }
}
