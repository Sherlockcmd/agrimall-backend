package com.agrimall.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 下单接口返回，避免实体序列化差异 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPlacedVO {

    private Long id;
    private String orderNo;
    private Long productId;
    private String productTitle;
    private Integer quantity;
    private BigDecimal totalAmount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
}
