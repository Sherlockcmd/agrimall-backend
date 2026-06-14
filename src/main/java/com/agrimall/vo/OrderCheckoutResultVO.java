package com.agrimall.vo;

import com.agrimall.entity.Order;
import com.agrimall.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCheckoutResultVO {

    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private Integer status;
    private LocalDateTime createTime;
    private List<Line> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Line {
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
    }

    public static OrderCheckoutResultVO from(Order o) {
        if (o == null) {
            return null;
        }
        List<Line> lines = o.getItems() == null ? null : o.getItems().stream()
                .map(i -> Line.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());
        return OrderCheckoutResultVO.builder()
                .id(o.getId())
                .orderNo(o.getOrderNo())
                .totalAmount(o.getTotalAmount())
                .status(o.getStatus())
                .createTime(o.getCreateTime())
                .items(lines)
                .build();
    }
}
