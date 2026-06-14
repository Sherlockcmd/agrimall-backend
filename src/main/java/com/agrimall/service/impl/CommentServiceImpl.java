package com.agrimall.service.impl;

import com.agrimall.dto.CommentCreateDTO;
import com.agrimall.entity.Comment;
import com.agrimall.entity.Product;
import com.agrimall.entity.User;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.mapper.CommentMapper;
import com.agrimall.service.CommentService;
import com.agrimall.service.ProductService;
import com.agrimall.service.UserService;
import com.agrimall.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final ProductService productService;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(CommentCreateDTO dto) {
        productService.getProductDetail(dto.getProductId());
        Comment comment = new Comment();
        comment.setProductId(dto.getProductId());
        comment.setContent(dto.getContent().trim());
        comment.setRating(dto.getRating() != null ? dto.getRating() : 5);
        comment.setUserId(SecurityUtils.getCurrentUserId());
        if (!save(comment)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "评论失败");
        }
    }

    @Override
    public List<Comment> getProductComments(Long productId) {
        return baseMapper.selectByProductId(productId);
    }

    @Override
    public List<Comment> getRecentProductComments(Long productId) {
        return baseMapper.selectRecentByProductId(productId);
    }

    @Override
    public long countByProductId(Long productId) {
        return count(new LambdaQueryWrapper<Comment>().eq(Comment::getProductId, productId));
    }

    @Override
    public IPage<Comment> pageMyComments(Page<Comment> page, Long userId) {
        LambdaQueryWrapper<Comment> q = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getUserId, userId)
                .orderByDesc(Comment::getCreateTime);
        return page(page, q);
    }

    @Override
    public IPage<Comment> pageAdminComments(Page<Comment> page, String keyword) {
        LambdaQueryWrapper<Comment> q = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            q.like(Comment::getContent, keyword.trim());
        }
        q.orderByDesc(Comment::getCreateTime);
        IPage<Comment> result = page(page, q);
        fillAdminDisplay(result.getRecords());
        return result;
    }

    private void fillAdminDisplay(List<Comment> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> pids = list.stream().map(Comment::getProductId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> uids = list.stream().map(Comment::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> titles = pids.isEmpty()
                ? Collections.emptyMap()
                : productService.listByIds(pids).stream()
                .collect(Collectors.toMap(Product::getId, Product::getTitle, (a, b) -> a));
        Map<Long, String> unames = uids.isEmpty()
                ? Collections.emptyMap()
                : userService.listByIds(uids).stream()
                .collect(Collectors.toMap(User::getId,
                        u -> StringUtils.hasText(u.getNickname()) ? u.getNickname() : u.getUsername(),
                        (a, b) -> a));
        for (Comment c : list) {
            if (c.getProductId() != null) {
                c.setProductTitle(titles.get(c.getProductId()));
            }
            if (c.getUserId() != null) {
                c.setUsername(unames.getOrDefault(c.getUserId(), "用户" + c.getUserId()));
            }
        }
    }
}
