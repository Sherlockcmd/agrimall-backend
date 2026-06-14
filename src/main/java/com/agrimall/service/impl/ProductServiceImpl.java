package com.agrimall.service.impl;

import com.agrimall.entity.Product;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.mapper.ProductMapper;
import com.agrimall.service.ProductImageService;
import com.agrimall.service.ProductService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductImageService productImageService;

    @Override
    public IPage<Product> getProductList(Page<Product> page, Integer categoryId, String keyword, Integer status, String sort) {
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String orderBy = resolveOrderBy(sort);
        return baseMapper.selectProductPage(page, categoryId, kw, status, orderBy);
    }

    private static String resolveOrderBy(String sort) {
        if (!StringUtils.hasText(sort)) {
            return null;
        }
        switch (sort.trim()) {
            case "price_asc":
                return "price_asc";
            case "price_desc":
                return "price_desc";
            case "time_desc":
                return null;
            default:
                return null;
        }
    }

    @Override
    public Product getProductDetail(Long id) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createProduct(Product product) {
        if (!StringUtils.hasText(product.getTitle())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品标题不能为空");
        }
        if (product.getPrice() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "现价不能为空");
        }
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        if (!StringUtils.hasText(product.getUnit())) {
            product.setUnit("斤");
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }
        boolean ok = save(product);
        if (ok && product.getImagePaths() != null && !product.getImagePaths().isEmpty()) {
            productImageService.replaceProductImages(product.getId(), product.getImagePaths());
        } else if (ok && product.getImagePaths() == null && StringUtils.hasText(product.getMainImage())) {
            productImageService.ensureGalleryFromMainImage(product.getId(), product.getMainImage());
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProduct(Product product) {
        if (product.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "id不能为空");
        }
        if (getById(product.getId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        boolean ok = updateById(product);
        if (ok && product.getImagePaths() != null) {
            productImageService.replaceProductImages(product.getId(), product.getImagePaths());
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Long id) {
        productImageService.deleteByProductId(id);
        return removeById(id);
    }
}
