package com.agrimall.controller;

import com.agrimall.dto.OrderCheckoutRequest;
import com.agrimall.entity.Order;
import com.agrimall.service.OrderService;
import com.agrimall.utils.Result;
import com.agrimall.utils.SecurityUtils;
import com.agrimall.vo.OrderCheckoutResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户订单（/api/orders）
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Result<List<Order>> myOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.ok(orderService.getUserOrders(userId));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<OrderCheckoutResultVO> checkout(@Valid @RequestBody OrderCheckoutRequest req) {
        Long userId = SecurityUtils.getCurrentUserId();
        Order order = orderService.checkoutFromCart(userId, req);
        return Result.ok(OrderCheckoutResultVO.from(order));
    }

    /** 毕设演示：待付款订单可一键模拟支付 */
    @PostMapping("/{id}/mock-pay")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> mockPay(@PathVariable Long id) {
        orderService.payOrder(SecurityUtils.getCurrentUserId(), id);
        return Result.ok();
    }
}
