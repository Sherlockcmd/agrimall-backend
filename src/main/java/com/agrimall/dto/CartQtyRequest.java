package com.agrimall.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class CartQtyRequest {

    @NotNull
    @Min(1)
    private Integer quantity;
}
