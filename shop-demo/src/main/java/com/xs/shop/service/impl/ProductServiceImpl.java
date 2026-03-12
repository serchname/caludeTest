package com.xs.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.entity.Product;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.mapper.ProductMapper;
import com.xs.shop.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商品服务实现类
 * @author xs
 * @since 2026-03-04
 */
@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Page<Product> listByPage(Integer current, Integer size, Long categoryId, String keyword) {
        Page<Product> page = new Page<>(current, size);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1); // 只查询上架商品

        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(Product::getName, keyword)
                .or()
                .like(Product::getDescription, keyword)
            );
        }

        wrapper.orderByDesc(Product::getCreateTime);

        return productMapper.selectPage(page, wrapper);
    }

    @Override
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    @Override
    public List<Product> listRecommend(Integer limit) {
        // 简单实现：按销量排序
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales);
        if (limit != null) {
            wrapper.last("LIMIT " + limit);
        }
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> listNew(Integer limit) {
        // 按创建时间倒序
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
                .orderByDesc(Product::getCreateTime);
        if (limit != null) {
            wrapper.last("LIMIT " + limit);
        }
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> listHot(Integer limit) {
        // 按销量排序
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales);
        if (limit != null) {
            wrapper.last("LIMIT " + limit);
        }
        return productMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseSales(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            product.setSales(product.getSales() + quantity);
            productMapper.updateById(product);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }
        product.setStock(product.getStock() - quantity);
        productMapper.updateById(product);
    }
}
