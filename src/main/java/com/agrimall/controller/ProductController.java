package com.agrimall.controller;

import com.agrimall.entity.Category;
import com.agrimall.entity.Product;
import com.agrimall.service.CategoryService;
import com.agrimall.service.CommentService;
import com.agrimall.service.ProductImageService;
import com.agrimall.service.ProductService;
import com.agrimall.utils.Result;
import com.agrimall.vo.ProductDetailVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.util.StringUtils;

/**
 * 商品 (/api/products)
 * <p><b>本控制器全部接口公开</b>（浏览商品与分类）</p>
 */
@RestController
@RequestMapping("/api/products")
@Validated
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CommentService commentService;
    private final ProductImageService productImageService;

    /**
     * 公开：分页列表（仅上架 status=1），支持分类、关键词、排序：time_desc | price_asc | price_desc
     */
    @GetMapping
    public Result<IPage<Product>> list(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "time_desc") String sort) {
        Page<Product> p = new Page<>(page, size);
        return Result.ok(productService.getProductList(p, categoryId, keyword, 1, sort));
    }

    /**
     * 公开：全部分类（仅启用）
     */
    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        LambdaQueryWrapper<Category> q = new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId);
        return Result.ok(categoryService.list(q));
    }

    /**
     * 公开：商品详情 + 评论条数
     */
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable @Positive Long id) {
        Product product = productService.getProductDetail(id);
        long commentCount = commentService.countByProductId(id);
        List<String> gallery = new ArrayList<>(productImageService.listPathsByProductId(id));
        if (gallery.isEmpty() && StringUtils.hasText(product.getMainImage())) {
            gallery = Collections.singletonList(product.getMainImage());
        }
        return Result.ok(new ProductDetailVO(
                product,
                commentCount,
                commentService.getRecentProductComments(id),
                gallery));
    }
}
