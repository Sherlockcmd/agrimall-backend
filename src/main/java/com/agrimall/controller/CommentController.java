package com.agrimall.controller;

import com.agrimall.dto.CommentCreateDTO;
import com.agrimall.entity.Comment;
import com.agrimall.service.CommentService;
import com.agrimall.utils.Result;
import com.agrimall.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;
import java.util.List;

/**
 * 评论 (/api/comments)
 * <ul>
 *   <li>{@code GET /product/{productId}} — <b>公开</b></li>
 *   <li>{@code POST /} — <b>需登录</b></li>
 *   <li>{@code GET /my} — <b>需登录</b></li>
 * </ul>
 */
@RestController
@RequestMapping("/api/comments")
@Validated
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/product/{productId}")
    public Result<List<Comment>> listByProduct(@PathVariable @Positive Long productId) {
        return Result.ok(commentService.getProductComments(productId));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Void> create(@Valid @RequestBody CommentCreateDTO dto) {
        commentService.addComment(dto);
        return Result.ok();
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public Result<IPage<Comment>> my(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        Page<Comment> p = new Page<>(page, size);
        return Result.ok(commentService.pageMyComments(p, SecurityUtils.getCurrentUserId()));
    }
}
