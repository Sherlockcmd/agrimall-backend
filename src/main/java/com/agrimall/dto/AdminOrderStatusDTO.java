package com.agrimall.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class AdminOrderStatusDTO {

    /** 0~4，后台发货一般为 2 */
    @NotNull(message = "状态不能为空")
    @Min(0)
    @Max(4)
    private Integer status;

    /** 发货时可选填物流单号 */
    private String trackingNo;
}
