package com.agrimall.service.impl;

import com.agrimall.dto.OrderCheckoutRequest;
import com.agrimall.entity.Cart;
import com.agrimall.entity.Order;
import com.agrimall.entity.OrderItem;
import com.agrimall.entity.Product;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.mapper.OrderDaySumRow;
import com.agrimall.mapper.OrderItemMapper;
import com.agrimall.mapper.OrderMapper;
import com.agrimall.service.CartService;
import com.agrimall.service.OrderService;
import com.agrimall.service.ProductService;
import com.agrimall.vo.SalesTrendPoint;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private static final ZoneId CN = ZoneId.of("Asia/Shanghai");

    private final ProductService productService;
    private final OrderItemMapper orderItemMapper;
    private final CartService cartService;

    private static String generateOrderNo() {
        return "AG" + UUID.randomUUID().toString().replace("-", "");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order checkoutFromCart(Long userId, OrderCheckoutRequest req) {
        List<Cart> lines = cartService.list(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        if (lines.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车为空");
        }
        if (lines.size() > 50) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车商品种类过多");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> preparedItems = new ArrayList<>();

        for (Cart line : lines) {
            Long pid = line.getProductId();
            int qty = line.getQuantity() == null ? 0 : line.getQuantity();
            if (pid == null || qty < 1) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "购物车数据无效");
            }
            Product p = productService.getById(pid);
            if (p == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在：" + pid);
            }
            if (p.getStatus() == null || p.getStatus() != 1) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "商品已下架：" + p.getTitle());
            }
            int stock = p.getStock() == null ? 0 : p.getStock();
            if (stock < qty) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "库存不足：" + p.getTitle());
            }
            BigDecimal price = p.getPrice() == null ? BigDecimal.ZERO : p.getPrice();
            BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
            total = total.add(lineTotal);

            OrderItem oi = new OrderItem();
            oi.setProductId(pid);
            oi.setProductName(p.getTitle());
            oi.setProductImage(p.getMainImage());
            oi.setPrice(price);
            oi.setQuantity(qty);
            preparedItems.add(oi);

            p.setStock(stock - qty);
            p.setSales((p.getSales() == null ? 0 : p.getSales()) + qty);
            if (!productService.updateById(p)) {
                throw new BusinessException(ResultCode.SERVER_ERROR, "更新库存失败");
            }
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total.setScale(2, RoundingMode.HALF_UP));
        order.setStatus(1);
        order.setReceiverName(StringUtils.hasText(req.getReceiverName()) ? req.getReceiverName().trim() : null);
        order.setReceiverPhone(StringUtils.hasText(req.getReceiverPhone()) ? req.getReceiverPhone().trim() : null);
        order.setReceiverAddress(req.getReceiverAddress().trim());
        order.setPayTime(LocalDateTime.now());
        if (!save(order)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "创建订单失败");
        }

        for (OrderItem oi : preparedItems) {
            oi.setOrderId(order.getId());
            oi.setCreateTime(LocalDateTime.now());
            orderItemMapper.insert(oi);
        }

        cartService.clear(userId);

        order.setItems(preparedItems);
        return order;
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        List<Order> orders = baseMapper.selectByUserId(userId);
        attachOrderItems(orders);
        for (Order o : orders) {
            fillFirstProductTitle(o);
        }
        return orders;
    }

    @Override
    public void attachOrderItems(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        Set<Long> ids = orders.stream().map(Order::getId).collect(Collectors.toSet());
        List<OrderItem> all = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, ids));
        Map<Long, List<OrderItem>> byOrder = all.stream().collect(Collectors.groupingBy(OrderItem::getOrderId));
        for (Order o : orders) {
            o.setItems(byOrder.getOrDefault(o.getId(), new ArrayList<>()));
        }
    }

    private void fillFirstProductTitle(Order o) {
        if (o.getItems() != null && !o.getItems().isEmpty()) {
            o.setProductTitle(o.getItems().get(0).getProductName());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, Long orderId) {
        Order o = getById(orderId);
        if (o == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该订单");
        }
        if (o.getStatus() == null || o.getStatus() != 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "当前状态无需模拟支付");
        }
        o.setStatus(1);
        o.setPayTime(LocalDateTime.now());
        if (!updateById(o)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "操作失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUpdateOrderStatus(Long orderId, Integer newStatus, String trackingNo) {
        if (orderId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "订单 id 无效");
        }
        if (newStatus == null || newStatus < 0 || newStatus > 4) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "订单状态无效");
        }
        Order o = getById(orderId);
        if (o == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        int cur = o.getStatus() == null ? -1 : o.getStatus();
        if (newStatus == 2 && cur != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "仅「待发货」订单可发货");
        }
        if (newStatus == 3 && cur != 2) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "仅「已发货」订单可标记完成");
        }
        o.setStatus(newStatus);
        if (StringUtils.hasText(trackingNo)) {
            o.setTrackingNo(trackingNo.trim());
        }
        if (!updateById(o)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "更新订单状态失败");
        }
    }

    @Override
    public BigDecimal sumSalesAmountPaid() {
        BigDecimal v = baseMapper.sumSalesAmountPaid();
        return v != null ? v : BigDecimal.ZERO;
    }

    @Override
    public List<SalesTrendPoint> salesTrendLastDays(int days) {
        int d = Math.max(1, Math.min(days, 31));
        LocalDate end = LocalDate.now(CN);
        LocalDate start = end.minusDays(d - 1L);
        LocalDateTime startDt = start.atStartOfDay();
        List<OrderDaySumRow> rows = baseMapper.sumSalesGroupedByDay(startDt);
        Map<LocalDate, BigDecimal> map = rows.stream()
                .filter(r -> r.getStatDay() != null)
                .collect(Collectors.toMap(OrderDaySumRow::getStatDay, OrderDaySumRow::getAmount, BigDecimal::add));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<SalesTrendPoint> out = new ArrayList<>();
        for (LocalDate cur = start; !cur.isAfter(end); cur = cur.plusDays(1)) {
            BigDecimal amt = map.getOrDefault(cur, BigDecimal.ZERO);
            out.add(SalesTrendPoint.builder().date(cur.format(fmt)).amount(amt).build());
        }
        return out;
    }

    @Override
    public void adminEnrichOrders(List<Order> records) {
        attachOrderItems(records);
        if (records != null) {
            for (Order o : records) {
                fillFirstProductTitle(o);
            }
        }
    }
}
