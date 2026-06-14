package com.agrimall.service.impl;

import com.agrimall.entity.Category;
import com.agrimall.mapper.CategoryMapper;
import com.agrimall.service.CategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
}
