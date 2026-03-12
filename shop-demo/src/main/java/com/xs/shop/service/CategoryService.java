package com.xs.shop.service;

import com.xs.shop.entity.Category;

import java.util.List;

/**
 * 商品分类服务接口
 * @author xs
 * @since 2026-03-04
 */
public interface CategoryService {

    /**
     * 查询所有一级分类
     * @return 分类列表
     */
    List<Category> listFirstLevel();

    /**
     * 根据父 ID 查询子分类
     * @param parentId 父分类 ID
     * @return 分类列表
     */
    List<Category> listByParentId(Long parentId);

    /**
     * 查询所有分类（树形结构）
     * @return 分类树
     */
    List<Category> listTree();

    /**
     * 根据 ID 查询分类
     * @param id 分类 ID
     * @return 分类
     */
    Category getById(Long id);
}
