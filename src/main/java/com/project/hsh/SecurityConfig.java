package com.project.hsh;

import com.project.hsh.Jwt.JwtAuthenticationEntryPoint;
import com.project.hsh.Jwt.JwtAuthenticationFilter;
import com.project.hsh.Jwt.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration  @RequiredArgsConstructor
public class SecurityConfig {
    private final JwtUtil jwtUtil;

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationEntryPoint jwtAuthenticationEntryPoint() {
        return new JwtAuthenticationEntryPoint();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtUtil);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();

        cors.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:5500",
                "http://127.0.0.1:5500"
        ));

        cors.setAllowedMethods(List.of("GET" , "POST" , "PUT" , "DELETE" , "PATCH" , "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization" , "Content-Type"));
        cors.setExposedHeaders(List.of("Authorization"));

        // 지금은 Bearer 토큰 방식이라 쿠키 인증 안 씀
        cors.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**" , cors);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.cors(Customizer.withDefaults());

        http.csrf(AbstractHttpConfigurer::disable);
        http.formLogin(AbstractHttpConfigurer::disable);
        http.httpBasic(AbstractHttpConfigurer::disable);
        http.logout(AbstractHttpConfigurer::disable);

        http.sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        http.exceptionHandling(e ->
                e.authenticationEntryPoint(jwtAuthenticationEntryPoint())
        );

        http.authorizeHttpRequests(auth -> {
            // preflight 요청 허용.
            auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();

            // 회원가입 / 로그인 허용.
            auth.requestMatchers("/auth/**").permitAll();

            // 게시글 조회 / 댓글 조회는 비로그인도 허용.
            auth.requestMatchers(HttpMethod.GET , "/posts").permitAll();
            auth.requestMatchers(HttpMethod.GET , "/posts/*").permitAll();
            auth.requestMatchers(HttpMethod.GET , "/posts/*/comments").permitAll();

            // 그 외는 로그인 필요.
            auth.anyRequest().authenticated();
        });
        return http.build();
    }
}
