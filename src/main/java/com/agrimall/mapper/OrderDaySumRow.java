package com.agrimall.mapper;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MyBatis 映射：按日聚合销售额（仅 SELECT 结果，非表实体）
 */
@Data
public class OrderDaySumRow {

    private LocalDate statDay;

    private BigDecimal amount;
}
