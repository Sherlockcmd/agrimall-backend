package com.agrimall.controller;

import com.agrimall.dto.UserUpdateProfileDTO;
import com.agrimall.service.MediaAssetService;
import com.agrimall.service.UserService;
import com.agrimall.utils.Result;
import com.agrimall.utils.SecurityUtils;
import com.agrimall.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * 用户中心 (/api/user)
 * <p><b>均需登录</b>（Bearer JWT）</p>
 */
@RestController
@RequestMapping("/api/user")
@Validated
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserController {

    private final UserService userService;
    private final MediaAssetService mediaAssetService;

    /**
     * 需登录：个人资料（同 /api/auth/info，便于前端按资源划分）
     */
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.ok(userService.getUserInfo(SecurityUtils.getCurrentUserId()));
    }

    /**
     * 需登录：修改昵称、头像 URL、手机、邮箱等
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UserUpdateProfileDTO dto) {
        userService.updateProfile(SecurityUtils.getCurrentUserId(), dto);
        return Result.ok();
    }

    /**
     * 需登录：上传头像（写入 media_asset BLOB，并更新用户头像引用）
     */
    @PostMapping("/avatar")
    public Result<String> avatar(@RequestParam("file") MultipartFile file) throws java.io.IOException {
        String path = mediaAssetService.saveFromMultipart(file);
        UserUpdateProfileDTO dto = new UserUpdateProfileDTO();
        dto.setAvatar(path);
        userService.updateProfile(SecurityUtils.getCurrentUserId(), dto);
        return Result.ok(path);
    }
}
