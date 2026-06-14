package com.agrimall.controller;

import com.agrimall.dto.LoginRequest;
import com.agrimall.dto.RegisterRequest;
import com.agrimall.service.UserService;
import com.agrimall.utils.Result;
import com.agrimall.utils.SecurityUtils;
import com.agrimall.vo.LoginVO;
import com.agrimall.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 认证模块 (/api/auth)
 * <ul>
 *   <li>{@code POST /login} — <b>公开</b>，返回 token 与用户信息</li>
 *   <li>{@code POST /register} — <b>公开</b></li>
 *   <li>{@code GET /info} — <b>需登录</b>（Bearer JWT）</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
@Validated
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 公开：用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(userService.login(req));
    }

    /**
     * 公开：用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest req) {
        userService.register(req);
        return Result.ok();
    }

    /**
     * 需登录：当前 token 对应用户基本信息
     */
    @GetMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public Result<UserVO> info() {
        return Result.ok(userService.getUserInfo(SecurityUtils.getCurrentUserId()));
    }
}
