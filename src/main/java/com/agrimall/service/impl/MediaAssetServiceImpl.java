package com.agrimall.service.impl;

import com.agrimall.entity.MediaAsset;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.mapper.MediaAssetMapper;
import com.agrimall.service.MediaAssetService;
import com.agrimall.util.DemoImageBytes;
import com.agrimall.util.MediaUrlUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MediaAssetServiceImpl extends ServiceImpl<MediaAssetMapper, MediaAsset> implements MediaAssetService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;

    @Override
    public MediaAsset requireById(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "资源不存在");
        }
        MediaAsset a = getById(id);
        if (a == null || a.getImageData() == null || a.getImageData().length == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "资源不存在");
        }
        return a;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveFromMultipart(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件不能为空");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片不能超过 5MB");
        }
        String mime = normalizeMime(file.getContentType());
        assertAllowedImage(mime);
        byte[] bytes = file.getBytes();
        return saveBytes(bytes, mime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveBytes(byte[] data, String mime) {
        if (data == null || data.length == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片数据为空");
        }
        String m = normalizeMime(mime);
        assertAllowedImage(m);
        MediaAsset asset = new MediaAsset();
        asset.setImageData(data);
        asset.setImageMime(m);
        if (!save(asset)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "保存图片失败");
        }
        return MediaUrlUtils.publicAssetUrl(asset.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long ensureDemoPlaceholderAsset() {
        if (count() > 0) {
            List<MediaAsset> list = list(new LambdaQueryWrapper<MediaAsset>()
                    .orderByAsc(MediaAsset::getId)
                    .last("LIMIT 1"));
            return list.isEmpty() ? 0L : list.get(0).getId();
        }
        saveBytes(DemoImageBytes.PNG_BYTES, "image/png");
        List<MediaAsset> list = list(new LambdaQueryWrapper<MediaAsset>()
                .orderByAsc(MediaAsset::getId)
                .last("LIMIT 1"));
        return list.isEmpty() ? 0L : list.get(0).getId();
    }

    private static String normalizeMime(String mime) {
        if (!StringUtils.hasText(mime)) {
            return "application/octet-stream";
        }
        String m = mime.toLowerCase(Locale.ROOT).trim();
        if ("image/jpg".equals(m)) {
            return "image/jpeg";
        }
        return m;
    }

    private static void assertAllowedImage(String mime) {
        if (!"image/jpeg".equals(mime) && !"image/png".equals(mime)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "仅支持 JPG、PNG 图片");
        }
    }
}
