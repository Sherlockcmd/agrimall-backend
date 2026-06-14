package com.agrimall.service.impl;

import com.agrimall.entity.Notice;
import com.agrimall.mapper.NoticeMapper;
import com.agrimall.service.NoticeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
}
