package com.agrimall.controller;

import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.service.MediaAssetService;
import com.agrimall.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传：{@code POST /api/upload}?type=avatar|product ，需登录；jpg/png；返回 {@code /api/media/asset/{id}}。
 */
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final MediaAssetService mediaAssetService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<String> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "product") String type) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件不能为空");
        }
        try {
            if ("avatar".equalsIgnoreCase(type.trim())) {
                return Result.ok(mediaAssetService.saveFromMultipart(file));
            }
            return Result.ok(mediaAssetService.saveFromMultipart(file));
        } catch (java.io.IOException e) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "读取上传文件失败");
        }
    }
}
