package com.agrimall.service;

import com.agrimall.entity.ProductImage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ProductImageService extends IService<ProductImage> {

    void replaceProductImages(Long productId, List<String> relativePaths);

    List<String> listPathsByProductId(Long productId);

    void deleteByProductId(Long productId);

    /** 若无多图记录则把主图写入 product_image（初始化/迁移用） */
    void ensureGalleryFromMainImage(Long productId, String mainImagePath);
}
