package com.project.hsh.Jwt;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        Exception e = (Exception) request.getAttribute("exception");

        response.setContentType("application/json; charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        if (e instanceof ExpiredJwtException) {
            response.getWriter().write("""
                    {
                      "status" : 401,
                      "message" : "액세스 토큰이 만료되었습니다."
                    }
                    """);
            return;
        }

        if (e instanceof JwtException) {
            response.getWriter().write("""
                    {
                      "status" : 401,
                      "message" : "유효하지 않은 토큰입니다."
                    }
                    """);
            return;
        }

        response.getWriter().write("""
                {
                  "status" : 401,
                  "message" : "인증이 필요합니다."
                }
                """);
    }
}
