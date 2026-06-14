package com.agrimall.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class OrderCreateRequest {

    private String address;

    private String phone;

    @NotEmpty(message = "请选择商品")
    @Valid
    private List<OrderLineItem> items;
}
