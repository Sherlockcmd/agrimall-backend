package com.agrimall.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private Long userId;

    private String content;

    /** 评分 1-5 */
    private Integer rating;

    /** 联表查询展示用，非表字段 */
    @TableField(exist = false)
    private String username;

    /** 后台列表展示 */
    @TableField(exist = false)
    private String productTitle;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
