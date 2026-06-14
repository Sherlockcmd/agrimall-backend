package com.agrimall.service;

import com.agrimall.entity.MediaAsset;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface MediaAssetService {

    MediaAsset requireById(Long id);

    /**
     * 将 multipart 读入内存后写入 media_asset，返回对外 URL 路径（不含域名）。
     */
    String saveFromMultipart(MultipartFile file) throws IOException;

    /** 写入二进制并返回 URL 路径 */
    String saveBytes(byte[] data, String mime);

    /** 确保库中至少有一张演示用图片，返回其 id */
    long ensureDemoPlaceholderAsset();
}
