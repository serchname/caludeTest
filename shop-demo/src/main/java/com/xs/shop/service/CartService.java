package com.xs.shop.service;

import com.xs.shop.dto.CartItemDTO;
import com.xs.shop.entity.CartItem;

import java.util.List;

/**
 * 购物车服务接口
 * @author xs
 * @since 2026-03-04
 */
public interface CartService {

    /**
     * 添加商品到购物车
     * @param userId 用户 ID
     * @param productId 商品 ID
     * @param quantity 数量
     */
    void addToCart(Long userId, Long productId, Integer quantity);

    /**
     * 查询用户购物车
     * @param userId 用户 ID
     * @return 购物车商品列表
     */
    List<CartItem> getCartItems(Long userId);

    /**
     * 更新购物车商品数量
     * @param userId 用户 ID
     * @param productId 商品 ID
     * @param quantity 数量
     */
    void updateQuantity(Long userId, Long productId, Integer quantity);

    /**
     * 删除购物车商品
     * @param userId 用户 ID
     * @param productId 商品 ID
     */
    void removeFromCart(Long userId, Long productId);

    /**
     * 清空购物车
     * @param userId 用户 ID
     */
    void clearCart(Long userId);

    /**
     * 批量选中商品
     * @param userId 用户 ID
     * @param productIds 商品 ID 列表
     * @param checked 选中状态
     */
    void batchUpdateChecked(Long userId, List<Long> productIds, Integer checked);

    /**
     * 获取选中的购物车商品
     * @param userId 用户 ID
     * @return 选中的购物车商品列表
     */
    List<CartItem> getCheckedCartItems(Long userId);
}
