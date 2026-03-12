package com.xs.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.dto.OrderDTO;
import com.xs.shop.entity.CartItem;
import com.xs.shop.entity.Order;
import com.xs.shop.entity.OrderItem;
import com.xs.shop.entity.Product;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.mapper.CartItemMapper;
import com.xs.shop.mapper.OrderItemMapper;
import com.xs.shop.mapper.OrderMapper;
import com.xs.shop.mapper.ProductMapper;
import com.xs.shop.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务实现类
 * @author xs
 * @since 2026-03-04
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, OrderDTO dto) {
        log.info("创建订单：userId={}, dto={}", userId, dto);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 从购物车商品创建订单
        if (dto.getCartItemIds() != null && !dto.getCartItemIds().isEmpty()) {
            for (Long cartItemId : dto.getCartItemIds()) {
                CartItem cartItem = cartItemMapper.selectById(cartItemId);
                if (cartItem == null || !cartItem.getUserId().equals(userId)) {
                    throw new BusinessException("购物车商品不存在");
                }

                Product product = productMapper.selectById(cartItem.getProductId());
                if (product == null) {
                    throw new BusinessException("商品不存在");
                }
                if (product.getStock() < cartItem.getQuantity()) {
                    throw new BusinessException("商品 " + product.getName() + " 库存不足");
                }
                if (product.getStatus() == 0) {
                    throw new BusinessException("商品 " + product.getName() + " 已下架");
                }

                OrderItem item = new OrderItem();
                item.setOrderId(null); // 稍后设置
                item.setOrderNo(null); // 稍后设置
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setProductImage(product.getImage());
                item.setProductPrice(product.getPrice());
                item.setQuantity(cartItem.getQuantity());
                item.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));

                orderItems.add(item);
                totalAmount = totalAmount.add(item.getTotalPrice());

                // 扣减库存
                product.setStock(product.getStock() - cartItem.getQuantity());
                productMapper.updateById(product);
            }
        }
        // 直接购买
        else if (dto.getProductId() != null && dto.getQuantity() != null) {
            Product product = productMapper.selectById(dto.getProductId());
            if (product == null) {
                throw new BusinessException("商品不存在");
            }
            if (product.getStock() < dto.getQuantity()) {
                throw new BusinessException("商品库存不足");
            }
            if (product.getStatus() == 0) {
                throw new BusinessException("商品已下架");
            }

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getImage());
            item.setProductPrice(product.getPrice());
            item.setQuantity(dto.getQuantity());
            item.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));

            orderItems.add(item);
            totalAmount = totalAmount.add(item.getTotalPrice());

            // 扣减库存
            product.setStock(product.getStock() - dto.getQuantity());
            productMapper.updateById(product);
        }
        else {
            throw new BusinessException("请选择商品");
        }

        // 计算总金额
        BigDecimal payAmount = totalAmount.add(dto.getFreightAmount() != null ? dto.getFreightAmount() : BigDecimal.ZERO);

        // 生成订单号
        String orderNo = generateOrderNo();

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setFreightAmount(dto.getFreightAmount() != null ? dto.getFreightAmount() : BigDecimal.ZERO);
        order.setStatus(0); // 待支付
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setRemark(dto.getRemark());

        orderMapper.insert(order);

        // 创建订单商品
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            orderItemMapper.insert(item);
        }

        // 删除购物车中选中的商品
        if (dto.getCartItemIds() != null && !dto.getCartItemIds().isEmpty()) {
            for (Long cartItemId : dto.getCartItemIds()) {
                cartItemMapper.deleteById(cartItemId);
            }
        }

        log.info("创建订单成功：orderNo={}", orderNo);
        return orderNo;
    }

    @Override
    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public Order getByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        return orderMapper.selectOne(wrapper);
    }

    @Override
    public Order getDetail(String orderNo) {
        return getByOrderNo(orderNo);
    }

    @Override
    public Page<Order> listByUser(Long userId, Integer current, Integer size, Integer status) {
        Page<Order> page = new Page<>(current, size);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        return orderMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, String orderNo) {
        Order order = getByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只能取消待支付订单");
        }

        order.setStatus(4); // 已取消
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 恢复库存
        List<OrderItem> items = getOrderItems(orderNo);
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                productMapper.updateById(product);
            }
        }

        log.info("取消订单成功：orderNo={}", orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, String orderNo) {
        Order order = getByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态不正确");
        }

        order.setStatus(1); // 已支付
        order.setPaymentTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("支付订单成功：orderNo={}", orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long userId, String orderNo) {
        Order order = getByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("只能确认已发货订单");
        }

        order.setStatus(3); // 已完成
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("确认收货成功：orderNo={}", orderNo);
    }

    @Override
    public List<OrderItem> getOrderItems(String orderNo) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderNo, orderNo);
        return orderItemMapper.selectList(wrapper);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }
}
