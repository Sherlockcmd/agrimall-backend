package com.agrimall.config;



import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.web.cors.CorsConfiguration;

import org.springframework.web.cors.CorsConfigurationSource;

import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.web.servlet.config.annotation.CorsRegistry;

import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;



import java.util.Arrays;



/**

 * 与 {@code allowCredentials(true)} 配合时不能使用 {@code *} 作为 origin，需显式列出前端开发地址。

 */

@Configuration

public class CorsConfig implements WebMvcConfigurer {



    static final String[] FRONTEND_DEV_ORIGINS = {

            "http://localhost:5173",

            "http://127.0.0.1:5173",

            "http://localhost:3000",

            "http://127.0.0.1:3000"

    };



    @Override

    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("/**")

                .allowedOrigins(FRONTEND_DEV_ORIGINS)

                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")

                .allowedHeaders("*")

                .exposedHeaders("*")

                .allowCredentials(true)

                .maxAge(3600);

    }



    @Bean

    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(Arrays.asList(FRONTEND_DEV_ORIGINS));

        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        config.setAllowedHeaders(Arrays.asList("*"));

        config.setExposedHeaders(Arrays.asList("*"));

        config.setAllowCredentials(true);

        config.setMaxAge(3600L);



        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;

    }

}


