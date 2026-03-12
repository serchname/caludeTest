package com.xs.shop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.entity.Product;
import com.xs.shop.service.ProductService;
import com.xs.shop.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 * @author xs
 * @since 2026-03-04
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 分页查询商品
     * @param current 当前页
     * @param size 每页大小
     * @param categoryId 分类 ID（可选）
     * @param keyword 搜索关键词（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<Page<Product>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        Page<Product> page = productService.listByPage(current, size, categoryId, keyword);
        return Result.success(page);
    }

    /**
     * 商品详情
     * @param id 商品 ID
     * @return 商品详情
     */
    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        Product product = productService.getById(id);
        return Result.success(product);
    }

    /**
     * 推荐商品
     * @param limit 数量
     * @return 商品列表
     */
    @GetMapping("/recommend")
    public Result<List<Product>> recommend(
            @RequestParam(defaultValue = "4") Integer limit) {
        List<Product> list = productService.listRecommend(limit);
        return Result.success(list);
    }

    /**
     * 新品商品
     * @param limit 数量
     * @return 商品列表
     */
    @GetMapping("/new")
    public Result<List<Product>> listNew(
            @RequestParam(defaultValue = "4") Integer limit) {
        List<Product> list = productService.listNew(limit);
        return Result.success(list);
    }

    /**
     * 热销商品
     * @param limit 数量
     * @return 商品列表
     */
    @GetMapping("/hot")
    public Result<List<Product>> listHot(
            @RequestParam(defaultValue = "4") Integer limit) {
        List<Product> list = productService.listHot(limit);
        return Result.success(list);
    }

    /**
     * 搜索商品
     * @param keyword 关键词
     * @param size 数量限制
     * @return 商品列表
     */
    @GetMapping("/search")
    public Result<Page<Product>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Product> page = productService.listByPage(current, size, null, keyword);
        return Result.success(page);
    }
}
