package com.agrimall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 从数据库购物车结算；收货信息简化为文本录入。
 */
@Data
public class OrderCheckoutRequest {

    private String receiverName;

    private String receiverPhone;

    @NotBlank(message = "请填写收货地址")
    private String receiverAddress;
}
