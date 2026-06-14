package com.agrimall.vo;



import com.agrimall.entity.Comment;

import com.agrimall.entity.Product;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.util.List;



@Data

@NoArgsConstructor

@AllArgsConstructor

public class ProductDetailVO {



    private Product product;

    /** 评论总条数 */

    private Long commentCount;

    /** 最近 3 条评论（含用户名） */
    private List<Comment> recentComments;

    /** 商品图集相对路径（product_image 表） */
    private List<String> galleryImages;

}


