package com.xs.shop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 * @author xs
 * @since 2026-03-04
 */
public interface ProductService {

    /**
     * 分页查询商品
     * @param current 当前页
     * @param size 每页大小
     * @param categoryId 分类 ID（可选）
     * @param keyword 搜索关键词（可选）
     * @return 分页结果
     */
    Page<Product> listByPage(Integer current, Integer size, Long categoryId, String keyword);

    /**
     * 根据 ID 查询商品
     * @param id 商品 ID
     * @return 商品
     */
    Product getById(Long id);

    /**
     * 查询推荐商品
     * @param limit 数量限制
     * @return 商品列表
     */
    List<Product> listRecommend(Integer limit);

    /**
     * 查询新品
     * @param limit 数量限制
     * @return 商品列表
     */
    List<Product> listNew(Integer limit);

    /**
     * 查询热销商品
     * @param limit 数量限制
     * @return 商品列表
     */
    List<Product> listHot(Integer limit);

    /**
     * 增加销量
     * @param productId 商品 ID
     * @param quantity 数量
     */
    void increaseSales(Long productId, Integer quantity);

    /**
     * 扣减库存
     * @param productId 商品 ID
     * @param quantity 数量
     */
    void decreaseStock(Long productId, Integer quantity);
}
