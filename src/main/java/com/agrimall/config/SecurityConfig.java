package com.agrimall.config;

import com.agrimall.interceptor.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.agrimall.utils.Result;
import com.agrimall.enums.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * <pre>
 * 无 Session，JWT + {@link JwtAuthenticationFilter}。
 *
 * 放行：     /api/auth/** ，/api/products/** ，/api/notices/** ，GET /api/media/** ，以及 GET /api/comments/product/**
 * 需认证：  /api/user/** ，/api/orders/** ，/api/comments（POST）及 /api/comments/**（含 /my 等）
 * 管理员：  /api/admin/**（ROLE_ADMIN）
 *
 * 未认证访问受保护资源 → 401 JSON；权限不足 → 403 JSON（见下方 EntryPoint / AccessDeniedHandler）。
 * </pre>
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorsConfigurationSource corsConfigurationSource;
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .cors().configurationSource(corsConfigurationSource)
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .antMatchers("/health", "/error").permitAll()
                .antMatchers("/api/auth/**", "/api/products/**", "/api/notices/**")
                .permitAll()
                .antMatchers(HttpMethod.GET, "/api/media/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/comments/product/**").permitAll()
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/api/user/**", "/api/orders/**", "/api/cart/**").authenticated()
                .antMatchers(HttpMethod.POST, "/api/comments").authenticated()
                .antMatchers("/api/comments/**").authenticated()
                .anyRequest().authenticated()
                .and()
                .exceptionHandling()
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
                .and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 认证失败（未登录、token 无效等）：401 + 统一 Result JSON。
     */
    private AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, ex) -> {
            try {
                writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, Result.fail(ResultCode.UNAUTHORIZED));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    /**
     * 已认证但权限不足（如非管理员访问 /api/admin）：403 + 统一 Result JSON。
     */
    private AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) -> {
            try {
                writeJson(response, HttpServletResponse.SC_FORBIDDEN, Result.fail(ResultCode.FORBIDDEN));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    private void writeJson(HttpServletResponse response, int status, Result<?> body) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), body);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
