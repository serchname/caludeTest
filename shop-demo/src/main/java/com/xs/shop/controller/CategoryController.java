package com.xs.shop.controller;

import com.xs.shop.entity.Category;
import com.xs.shop.service.CategoryService;
import com.xs.shop.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 * @author xs
 * @since 2026-03-04
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询所有一级分类
     * @return 分类列表
     */
    @GetMapping("/first")
    public Result<List<Category>> listFirstLevel() {
        List<Category> list = categoryService.listFirstLevel();
        return Result.success(list);
    }

    /**
     * 查询子分类
     * @param parentId 父分类 ID
     * @return 分类列表
     */
    @GetMapping("/children")
    public Result<List<Category>> listChildren(
            @RequestParam Long parentId) {
        List<Category> list = categoryService.listByParentId(parentId);
        return Result.success(list);
    }

    /**
     * 查询所有分类（树形）
     * @return 分类树
     */
    @GetMapping("/tree")
    public Result<List<Category>> listTree() {
        List<Category> list = categoryService.listTree();
        return Result.success(list);
    }

    /**
     * 根据 ID 查询分类
     * @param id 分类 ID
     * @return 分类
     */
    @GetMapping("/{id}")
    public Result<Category> detail(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return Result.success(category);
    }
}
