package com.agrimall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 全站图片统一存 MySQL BLOB，不落本地磁盘。
 */
@Data
@TableName("media_asset")
public class MediaAsset {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("image_data")
    private byte[] imageData;

    @TableField("image_mime")
    private String imageMime;

    @TableField("create_time")
    private LocalDateTime createTime;
}
