package com.agrimall.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartLineVO {

    private Long productId;
    private String title;
    private String image;
    private BigDecimal price;
    private Integer quantity;
    private Integer stock;
}
