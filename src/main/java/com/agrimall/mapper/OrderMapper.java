package com.agrimall.mapper;

import com.agrimall.entity.Order;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT * FROM orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Order> selectByUserId(@Param("userId") Long userId);

    /** 已支付/已发货/已完成订单的销售总额 */
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN (1, 2, 3)")
    BigDecimal sumSalesAmountPaid();

    @Select("SELECT DATE(create_time) AS stat_day, COALESCE(SUM(total_amount), 0) AS amount "
            + "FROM orders WHERE status IN (1, 2, 3) AND create_time >= #{start} "
            + "GROUP BY DATE(create_time) ORDER BY stat_day ASC")
    List<OrderDaySumRow> sumSalesGroupedByDay(@Param("start") LocalDateTime start);
}
