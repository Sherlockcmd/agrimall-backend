package com.agrimall.service;

import com.agrimall.dto.CartMergeRequest;
import com.agrimall.entity.Cart;
import com.agrimall.vo.CartLineVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface CartService extends IService<Cart> {

    List<CartLineVO> listCart(Long userId);

    void addItem(Long userId, Long productId, int quantity);

    void setQuantity(Long userId, Long productId, int quantity);

    void removeItem(Long userId, Long productId);

    void clear(Long userId);

    void mergeGuestCart(Long userId, CartMergeRequest request);
}
