package com.agrimall.dto;

import lombok.Data;

import javax.validation.Valid;
import java.util.List;

@Data
public class CartMergeRequest {

    @Valid
    private List<CartMergeLine> lines;
}
