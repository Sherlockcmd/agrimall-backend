package com.agrimall.config;



import lombok.extern.slf4j.Slf4j;

import org.springframework.core.Ordered;

import org.springframework.core.annotation.Order;

import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;



import javax.servlet.FilterChain;

import javax.servlet.ServletException;

import javax.servlet.http.HttpServletRequest;

import javax.servlet.http.HttpServletResponse;

import java.io.IOException;



/**

 * 记录 HTTP 请求与耗时（不含请求体）。

 */

@Slf4j

@Component

@Order(Ordered.HIGHEST_PRECEDENCE)

public class RequestLoggingFilter extends OncePerRequestFilter {



    @Override

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)

            throws ServletException, IOException {

        long start = System.currentTimeMillis();

        try {

            filterChain.doFilter(request, response);

        } finally {

            long cost = System.currentTimeMillis() - start;

            log.info("{} {} {} -> {} ({} ms)",

                    request.getMethod(),

                    request.getRequestURI(),

                    queryString(request),

                    response.getStatus(),

                    cost);

        }

    }



    private static String queryString(HttpServletRequest request) {

        String q = request.getQueryString();

        return q == null || q.isEmpty() ? "" : "?" + q;

    }

}


