package com.xs.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xs.shop.entity.Category;
import com.xs.shop.mapper.CategoryMapper;
import com.xs.shop.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品分类服务实现类
 * @author xs
 * @since 2026-03-04
 */
@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> listFirstLevel() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getParentId, 0L)
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort);
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public List<Category> listByParentId(Long parentId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getParentId, parentId)
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort);
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public List<Category> listTree() {
        List<Category> result = new ArrayList<>();
        List<Category> firstLevel = listFirstLevel();

        for (Category first : firstLevel) {
            result.add(first);
            List<Category> children = listByParentId(first.getId());
            result.addAll(children);
        }

        return result;
    }

    @Override
    public Category getById(Long id) {
        return categoryMapper.selectById(id);
    }
}
