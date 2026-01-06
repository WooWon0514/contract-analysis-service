package com.example.demo.config;

import com.example.demo.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor // 생성자 주입을 위해 추가
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // H2 콘솔이나 기존 API는 인증 없이 접근 가능하게 설정
                        .requestMatchers("/h2-console/**", "/api/v1/contracts/**").permitAll()
                        .anyRequest().authenticated()
                )
                // H2 콘솔 사용을 위한 설정 (필요 없으면 삭제 가능)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService) // 우리가 만든 로직 연결!
                        )
                        .defaultSuccessUrl("/") // 로그인 성공 시 이동할 페이지
                );

        return http.build();
    }
}