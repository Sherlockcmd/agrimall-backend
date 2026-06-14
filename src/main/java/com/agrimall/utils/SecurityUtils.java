package com.agrimall.utils;

import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.security.AgrimallUserDetails;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 当前登录用户 ID：优先从 {@link AgrimallUserDetails} 读取，否则从 JWT Claims 解析。
     */
    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof AgrimallUserDetails) {
            return ((AgrimallUserDetails) principal).getUserId();
        }
        Object details = auth.getDetails();
        if (details instanceof Claims) {
            return claimUserId((Claims) details);
        }
        throw new BusinessException(ResultCode.UNAUTHORIZED, "无效认证信息");
    }

    private static Long claimUserId(Claims claims) {
        Object raw = claims.get(JwtUtils.CLAIM_USER_ID);
        if (raw == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "无效认证信息");
        }
        if (raw instanceof Integer) {
            return ((Integer) raw).longValue();
        }
        if (raw instanceof Long) {
            return (Long) raw;
        }
        if (raw instanceof Number) {
            return ((Number) raw).longValue();
        }
        throw new BusinessException(ResultCode.UNAUTHORIZED, "无效认证信息");
    }

    public static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录");
        }
        return auth.getName();
    }
}
