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
public class SalesTrendPoint {

    /** 展示用，如 04-07 */
    private String date;

    private BigDecimal amount;
}
