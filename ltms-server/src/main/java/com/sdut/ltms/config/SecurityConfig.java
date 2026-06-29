package com.sdut.ltms.config;

import com.sdut.ltms.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 登录接口允许匿名访问
                .requestMatchers("/api/v1/auth/login").permitAll()
                // OPTIONS请求放行（CORS预检）
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 管理员专用接口
                .requestMatchers("/api/v1/vehicles/**", "/api/v1/drivers/**").hasRole("ADMIN")
                // 结算：公司可查看，仅管理员可操作
                .requestMatchers(HttpMethod.GET, "/api/v1/settlements/**").hasAnyRole("ADMIN", "COMPANY")
                .requestMatchers(HttpMethod.POST, "/api/v1/settlements/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/settlements/**").hasRole("ADMIN")
                // 报表：公司可查看统计
                .requestMatchers(HttpMethod.GET, "/api/v1/reports/**").hasAnyRole("ADMIN", "COMPANY")
                .requestMatchers(HttpMethod.POST, "/api/v1/reports/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/reports/**").hasRole("ADMIN")
                // 运输公司可以更新任务状态
                .requestMatchers(HttpMethod.PUT, "/api/v1/tasks/*/status").hasAnyRole("ADMIN", "COMPANY")
                // 其他接口需要认证
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
