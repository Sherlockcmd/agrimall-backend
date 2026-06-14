package com.agrimall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("product_image")
public class ProductImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    /** 指向 media_asset.id；新数据仅用此字段 */
    private Long assetId;

    /** 历史 /uploads 相对路径，可为 null */
    private String imagePath;

    private Integer sortOrder;

    private LocalDateTime createTime;
}
