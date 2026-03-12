package com.xs.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xs.shop.entity.CartItem;
import com.xs.shop.entity.Product;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.mapper.CartItemMapper;
import com.xs.shop.mapper.ProductMapper;
import com.xs.shop.service.CartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 购物车服务实现类
 * @author xs
 * @since 2026-03-04
 */
@Slf4j
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(Long userId, Long productId, Integer quantity) {
        log.info("添加到购物车：userId={}, productId={}, quantity={}", userId, productId, quantity);

        // 检查商品是否存在
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // 检查库存
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        // 检查购物车是否已存在该商品
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId);
        CartItem existItem = cartItemMapper.selectOne(wrapper);

        if (existItem != null) {
            // 已存在，增加数量
            int newQuantity = existItem.getQuantity() + quantity;
            if (newQuantity > product.getStock()) {
                throw new BusinessException("商品数量超过库存");
            }
            existItem.setQuantity(newQuantity);
            existItem.setChecked(1);
            cartItemMapper.updateById(existItem);
        } else {
            // 不存在，新增
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(quantity);
            cartItem.setChecked(1);
            cartItemMapper.insert(cartItem);
        }

        log.info("添加到购物车成功：userId={}, productId={}", userId, productId);
    }

    @Override
    public List<CartItem> getCartItems(Long userId) {
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreateTime);
        return cartItemMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        log.info("更新购物车数量：userId={}, productId={}, quantity={}", userId, productId, quantity);

        if (quantity < 1) {
            throw new BusinessException("数量至少为 1");
        }

        // 检查商品库存
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId);
        CartItem cartItem = cartItemMapper.selectOne(wrapper);

        if (cartItem == null) {
            throw new BusinessException("购物车中无此商品");
        }

        cartItem.setQuantity(quantity);
        cartItemMapper.updateById(cartItem);

        log.info("更新购物车数量成功：userId={}, productId={}", userId, productId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(Long userId, Long productId) {
        log.info("删除购物车商品：userId={}, productId={}", userId, productId);

        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId);
        cartItemMapper.delete(wrapper);

        log.info("删除购物车商品成功：userId={}, productId={}", userId, productId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        log.info("清空购物车：userId={}", userId);

        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId);
        cartItemMapper.delete(wrapper);

        log.info("清空购物车成功：userId={}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateChecked(Long userId, List<Long> productIds, Integer checked) {
        log.info("批量更新选中状态：userId={}, productIds={}, checked={}", userId, productIds, checked);

        for (Long productId : productIds) {
            LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CartItem::getUserId, userId)
                    .eq(CartItem::getProductId, productId);
            CartItem cartItem = cartItemMapper.selectOne(wrapper);
            if (cartItem != null) {
                cartItem.setChecked(checked);
                cartItemMapper.updateById(cartItem);
            }
        }

        log.info("批量更新选中状态成功：userId={}", userId);
    }

    @Override
    public List<CartItem> getCheckedCartItems(Long userId) {
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
                .eq(CartItem::getChecked, 1)
                .orderByDesc(CartItem::getCreateTime);
        return cartItemMapper.selectList(wrapper);
    }
}
