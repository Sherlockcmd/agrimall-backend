package com.agrimall.controller;

import com.agrimall.entity.Notice;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.service.NoticeService;
import com.agrimall.utils.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;

/**
 * 公告 (/api/notices)
 * <p>列表与详情均为 <b>公开</b>，仅展示已启用公告（status=1）</p>
 */
@RestController
@RequestMapping("/api/notices")
@Validated
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public Result<IPage<Notice>> list(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        Page<Notice> p = new Page<>(page, size);
        LambdaQueryWrapper<Notice> q = new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getCreateTime);
        return Result.ok(noticeService.page(p, q));
    }

    @GetMapping("/{id}")
    public Result<Notice> detail(@PathVariable @Positive Integer id) {
        Notice notice = noticeService.getById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        }
        return Result.ok(notice);
    }
}
