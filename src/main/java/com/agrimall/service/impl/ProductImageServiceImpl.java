package com.agrimall.service.impl;

import com.agrimall.entity.Product;
import com.agrimall.entity.ProductImage;
import com.agrimall.mapper.ProductImageMapper;
import com.agrimall.mapper.ProductMapper;
import com.agrimall.service.ProductImageService;
import com.agrimall.util.MediaUrlUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl extends ServiceImpl<ProductImageMapper, ProductImage> implements ProductImageService {

    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceProductImages(Long productId, List<String> relativePaths) {
        remove(new LambdaQueryWrapper<ProductImage>().eq(ProductImage::getProductId, productId));
        if (relativePaths == null || relativePaths.isEmpty()) {
            syncMainImage(productId, null);
            return;
        }
        int sort = 0;
        for (String raw : relativePaths) {
            if (!StringUtils.hasText(raw)) {
                continue;
            }
            String trimmed = raw.trim();
            Long assetId = MediaUrlUtils.tryParseAssetId(trimmed);
            ProductImage pi = new ProductImage();
            pi.setProductId(productId);
            pi.setSortOrder(sort++);
            if (assetId != null) {
                pi.setAssetId(assetId);
                pi.setImagePath(null);
            } else {
                // 兼容：仍可能是旧版完整 URL 或其它相对路径（迁移后应仅剩 /api/media/asset/*）
                pi.setAssetId(null);
                pi.setImagePath(trimmed);
            }
            save(pi);
        }
        String firstDisplay = relativePaths.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .findFirst()
                .map(this::toDisplayUrl)
                .orElse(null);
        syncMainImage(productId, firstDisplay);
    }

    private String toDisplayUrl(String raw) {
        Long aid = MediaUrlUtils.tryParseAssetId(raw);
        if (aid != null) {
            return MediaUrlUtils.publicAssetUrl(aid);
        }
        return raw;
    }

    private void syncMainImage(Long productId, String mainPath) {
        Product p = productMapper.selectById(productId);
        if (p != null) {
            p.setMainImage(mainPath);
            productMapper.updateById(p);
        }
    }

    @Override
    public List<String> listPathsByProductId(Long productId) {
        List<ProductImage> list = list(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, productId)
                        .orderByAsc(ProductImage::getSortOrder)
                        .orderByAsc(ProductImage::getId));
        return list.stream().map(this::imageRowToUrl).filter(StringUtils::hasText).collect(Collectors.toList());
    }

    private String imageRowToUrl(ProductImage pi) {
        if (pi.getAssetId() != null) {
            return MediaUrlUtils.publicAssetUrl(pi.getAssetId());
        }
        return pi.getImagePath();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByProductId(Long productId) {
        remove(new LambdaQueryWrapper<ProductImage>().eq(ProductImage::getProductId, productId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ensureGalleryFromMainImage(Long productId, String mainImagePath) {
        if (productId == null || !StringUtils.hasText(mainImagePath)) {
            return;
        }
        long cnt = count(new LambdaQueryWrapper<ProductImage>().eq(ProductImage::getProductId, productId));
        if (cnt > 0) {
            return;
        }
        List<String> one = new ArrayList<>();
        one.add(mainImagePath.trim());
        replaceProductImages(productId, one);
    }
}
