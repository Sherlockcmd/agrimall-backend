package com.agrimall.controller;

import com.agrimall.entity.MediaAsset;
import com.agrimall.service.MediaAssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Positive;
import java.util.concurrent.TimeUnit;

/**
 * 从数据库 BLOB 输出图片字节，不读本地文件。
 */
@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaAssetService mediaAssetService;

    @GetMapping("/asset/{id}")
    public ResponseEntity<byte[]> asset(@PathVariable @Positive Long id) {
        MediaAsset a = mediaAssetService.requireById(id);
        MediaType mt = MediaType.APPLICATION_OCTET_STREAM;
        if (StringUtils.hasText(a.getImageMime())) {
            try {
                mt = MediaType.parseMediaType(a.getImageMime());
            } catch (Exception ignored) {
                // use octet-stream
            }
        }
        return ResponseEntity.ok()
                .contentType(mt)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
                .body(a.getImageData());
    }
}
