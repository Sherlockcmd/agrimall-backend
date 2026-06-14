package com.agrimall.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private Integer categoryId;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private String mainImage;

    /** 详情图 JSON 数组 */
    private String images;

    private String description;

    private String origin;

    private String unit;

    /** 销量统计 */
    private Integer sales;

    /** 0 下架 1 上架 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 管理端传入：商品多图相对路径，不入库，写入 product_image */
    @TableField(exist = false)
    private List<String> imagePaths;
}
