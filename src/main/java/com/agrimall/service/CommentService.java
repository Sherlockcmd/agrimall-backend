package com.agrimall.service;

import com.agrimall.dto.CommentCreateDTO;
import com.agrimall.entity.Comment;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface CommentService extends IService<Comment> {

    void addComment(CommentCreateDTO dto);

    List<Comment> getProductComments(Long productId);

    /** 商品详情用：最近 3 条评论（含 username） */
    List<Comment> getRecentProductComments(Long productId);

    long countByProductId(Long productId);

    IPage<Comment> pageMyComments(Page<Comment> page, Long userId);

    IPage<Comment> pageAdminComments(Page<Comment> page, String keyword);
}
