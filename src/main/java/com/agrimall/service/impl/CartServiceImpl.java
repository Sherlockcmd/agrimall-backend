package com.agrimall.service.impl;

import com.agrimall.dto.CartMergeLine;
import com.agrimall.dto.CartMergeRequest;
import com.agrimall.entity.Cart;
import com.agrimall.entity.Product;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.mapper.CartMapper;
import com.agrimall.service.CartService;
import com.agrimall.service.ProductService;
import com.agrimall.vo.CartLineVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    private final ProductService productService;

    @Override
    public List<CartLineVO> listCart(Long userId) {
        List<Cart> lines = list(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        if (lines.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> pids = lines.stream().map(Cart::getProductId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Product> pmap = productService.listByIds(pids).stream()
                .collect(Collectors.toMap(Product::getId, x -> x, (a, b) -> a));
        List<CartLineVO> out = new ArrayList<>();
        for (Cart c : lines) {
            Product p = pmap.get(c.getProductId());
            if (p == null) {
                continue;
            }
            out.add(CartLineVO.builder()
                    .productId(p.getId())
                    .title(p.getTitle())
                    .image(p.getMainImage())
                    .price(p.getPrice())
                    .quantity(c.getQuantity())
                    .stock(p.getStock())
                    .build());
        }
        return out;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addItem(Long userId, Long productId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "数量无效");
        }
        Product p = requireOnSaleProduct(productId);
        int stock = p.getStock() == null ? 0 : p.getStock();
        Cart existing = getOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId));
        int newQty = (existing == null ? 0 : existing.getQuantity()) + quantity;
        if (newQty > stock) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "库存不足：" + p.getTitle());
        }
        if (existing == null) {
            Cart c = new Cart();
            c.setUserId(userId);
            c.setProductId(productId);
            c.setQuantity(newQty);
            save(c);
        } else {
            existing.setQuantity(newQty);
            updateById(existing);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setQuantity(Long userId, Long productId, int quantity) {
        if (quantity < 1) {
            removeItem(userId, productId);
            return;
        }
        Product p = requireOnSaleProduct(productId);
        int stock = p.getStock() == null ? 0 : p.getStock();
        if (quantity > stock) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "库存不足");
        }
        Cart existing = getOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId));
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "购物车中无该商品");
        }
        existing.setQuantity(quantity);
        updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeItem(Long userId, Long productId) {
        remove(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clear(Long userId) {
        remove(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void mergeGuestCart(Long userId, CartMergeRequest request) {
        if (request == null || request.getLines() == null) {
            return;
        }
        for (CartMergeLine line : request.getLines()) {
            if (line.getProductId() == null || line.getQuantity() == null || line.getQuantity() < 1) {
                continue;
            }
            try {
                addItem(userId, line.getProductId(), line.getQuantity());
            } catch (BusinessException ex) {
                // 合并时单条失败则跳过，避免整单合并失败
            }
        }
    }

    private Product requireOnSaleProduct(Long productId) {
        Product p = productService.getById(productId);
        if (p == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        if (p.getStatus() == null || p.getStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品已下架");
        }
        return p;
    }
}
