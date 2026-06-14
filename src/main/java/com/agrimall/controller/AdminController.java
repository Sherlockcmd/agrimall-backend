package com.agrimall.controller;

import com.agrimall.dto.AdminOrderStatusDTO;
import com.agrimall.dto.AdminResetPasswordDTO;
import com.agrimall.dto.UserStatusUpdateDTO;
import com.agrimall.entity.Category;
import com.agrimall.entity.Comment;
import com.agrimall.entity.Notice;
import com.agrimall.entity.Order;
import com.agrimall.entity.Product;
import com.agrimall.service.CategoryService;
import com.agrimall.service.CommentService;
import com.agrimall.service.NoticeService;
import com.agrimall.service.OrderService;
import com.agrimall.service.ProductService;
import com.agrimall.service.UserService;
import com.agrimall.utils.Result;
import com.agrimall.vo.AdminDashboardVO;
import com.agrimall.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

/**
 * 后台管理 (/api/admin)
 * <p><b>均需管理员角色</b>（JWT 中 role=admin，即 ROLE_ADMIN）</p>
 */
@RestController
@RequestMapping("/api/admin")
@Validated
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final CommentService commentService;
    private final NoticeService noticeService;
    private final OrderService orderService;

    @GetMapping("/orders")
    public Result<IPage<Order>> adminOrders(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        Page<Order> p = new Page<>(page, size);
        IPage<Order> result = orderService.page(
                p,
                new LambdaQueryWrapper<Order>().orderByDesc(Order::getCreateTime));
        orderService.adminEnrichOrders(result.getRecords());
        return Result.ok(result);
    }

    @PutMapping("/orders/{id}/status")
    public Result<Void> adminUpdateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody AdminOrderStatusDTO dto) {
        orderService.adminUpdateOrderStatus(id, dto.getStatus(), dto.getTrackingNo());
        return Result.ok();
    }

    @GetMapping("/dashboard")
    public Result<AdminDashboardVO> dashboard() {
        AdminDashboardVO vo = AdminDashboardVO.builder()
                .userCount(userService.count())
                .productCount(productService.count())
                .orderCount(orderService.count())
                .commentCount(commentService.count())
                .noticeCount(noticeService.count())
                .totalSales(orderService.sumSalesAmountPaid())
                .salesTrend(orderService.salesTrendLastDays(7))
                .build();
        return Result.ok(vo);
    }

    @GetMapping("/categories")
    public Result<List<Category>> adminCategoryList() {
        List<Category> list = categoryService.list(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId));
        return Result.ok(list);
    }

    @PostMapping("/categories")
    public Result<Void> createCategory(@RequestBody Category category) {
        categoryService.save(category);
        return Result.ok();
    }

    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Integer id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.ok();
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Integer id) {
        categoryService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/users")
    public Result<IPage<UserVO>> users(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.ok(userService.pageUserVOs(page, size, keyword));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateDTO dto) {
        userService.updateStatus(id, dto.getStatus());
        return Result.ok();
    }

    @PutMapping("/users/{id}/password")
    public Result<Void> adminResetUserPassword(
            @PathVariable Long id,
            @Valid @RequestBody AdminResetPasswordDTO dto) {
        userService.adminResetPassword(id, dto.getPassword());
        return Result.ok();
    }

    /**
     * 后台商品列表（含下架），支持关键词；不按前台 status=1 过滤。
     */
    @GetMapping("/products")
    public Result<IPage<Product>> adminProductList(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) String keyword) {
        Page<Product> p = new Page<>(page, size);
        return Result.ok(productService.getProductList(p, null, keyword, null, "time_desc"));
    }

    @PostMapping("/products")
    public Result<Void> createProduct(@RequestBody Product product) {
        productService.createProduct(product);
        return Result.ok();
    }

    @PutMapping("/products/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.updateProduct(product);
        return Result.ok();
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.ok();
    }

    @GetMapping("/comments")
    public Result<IPage<Comment>> comments(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) String keyword) {
        Page<Comment> p = new Page<>(page, size);
        return Result.ok(commentService.pageAdminComments(p, keyword));
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/notices")
    public Result<IPage<Notice>> adminNotices(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        Page<Notice> p = new Page<>(page, size);
        return Result.ok(noticeService.page(
                p,
                new LambdaQueryWrapper<Notice>().orderByDesc(Notice::getCreateTime)));
    }

    @PostMapping("/notices")
    public Result<Void> createNotice(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.ok();
    }

    @PutMapping("/notices/{id}")
    public Result<Void> updateNotice(@PathVariable Integer id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeService.updateById(notice);
        return Result.ok();
    }

    @DeleteMapping("/notices/{id}")
    public Result<Void> deleteNotice(@PathVariable Integer id) {
        noticeService.removeById(id);
        return Result.ok();
    }
}
