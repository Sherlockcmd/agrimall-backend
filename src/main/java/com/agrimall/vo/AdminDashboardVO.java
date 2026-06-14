package com.agrimall.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardVO {

    private long userCount;
    private long productCount;
    private long orderCount;
    private long commentCount;
    private long noticeCount;

    /** 已付/已发货/已完成订单金额合计 */
    private BigDecimal totalSales;

    /** 近 7 天每日销售额 */
    private List<SalesTrendPoint> salesTrend;
}
