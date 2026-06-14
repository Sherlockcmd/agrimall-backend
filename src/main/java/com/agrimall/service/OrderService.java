package com.agrimall.service;

import com.agrimall.dto.OrderCheckoutRequest;
import com.agrimall.entity.Order;
import com.agrimall.vo.SalesTrendPoint;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService extends IService<Order> {

    /**
     * 从数据库购物车结算；单一主订单 + 多明细；状态为「待发货」。
     */
    Order checkoutFromCart(Long userId, OrderCheckoutRequest req);

    List<Order> getUserOrders(Long userId);

    void attachOrderItems(List<Order> orders);

    /** 模拟支付：待付款(0) → 待发货(1) */
    void payOrder(Long userId, Long orderId);

    void adminUpdateOrderStatus(Long orderId, Integer status, String trackingNo);

    BigDecimal sumSalesAmountPaid();

    List<SalesTrendPoint> salesTrendLastDays(int days);

    void adminEnrichOrders(List<Order> records);
}
