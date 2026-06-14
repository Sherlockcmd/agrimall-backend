package com.agrimall.service;

import com.agrimall.entity.Product;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ProductService extends IService<Product> {

    IPage<Product> getProductList(Page<Product> page, Integer categoryId, String keyword, Integer status, String sort);

    Product getProductDetail(Long id);

    boolean createProduct(Product product);

    boolean updateProduct(Product product);

    boolean deleteProduct(Long id);
}
