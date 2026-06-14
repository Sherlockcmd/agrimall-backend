package com.agrimall.controller;

import com.agrimall.dto.CartAddRequest;
import com.agrimall.dto.CartMergeRequest;
import com.agrimall.dto.CartQtyRequest;
import com.agrimall.service.CartService;
import com.agrimall.utils.Result;
import com.agrimall.utils.SecurityUtils;
import com.agrimall.vo.CartLineVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public Result<List<CartLineVO>> list() {
        return Result.ok(cartService.listCart(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/items")
    public Result<Void> add(@Valid @RequestBody CartAddRequest req) {
        cartService.addItem(SecurityUtils.getCurrentUserId(), req.getProductId(), req.getQuantity());
        return Result.ok();
    }

    @PutMapping("/items/{productId}")
    public Result<Void> setQty(@PathVariable Long productId, @Valid @RequestBody CartQtyRequest req) {
        cartService.setQuantity(SecurityUtils.getCurrentUserId(), productId, req.getQuantity());
        return Result.ok();
    }

    @DeleteMapping("/items/{productId}")
    public Result<Void> remove(@PathVariable Long productId) {
        cartService.removeItem(SecurityUtils.getCurrentUserId(), productId);
        return Result.ok();
    }

    @DeleteMapping
    public Result<Void> clear() {
        cartService.clear(SecurityUtils.getCurrentUserId());
        return Result.ok();
    }

    /** 登录后合并访客本地购物车 */
    @PostMapping("/merge")
    public Result<Void> merge(@Valid @RequestBody CartMergeRequest req) {
        cartService.mergeGuestCart(SecurityUtils.getCurrentUserId(), req);
        return Result.ok();
    }
}
