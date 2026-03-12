package com.xs.shop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.dto.OrderDTO;
import com.xs.shop.entity.Order;
import com.xs.shop.entity.OrderItem;

import java.util.List;

/**
 * 订单服务接口
 * @author xs
 * @since 2026-03-04
 */
public interface OrderService {

    /**
     * 创建订单
     * @param userId 用户 ID
     * @param dto 订单信息
     * @return 订单号
     */
    String createOrder(Long userId, OrderDTO dto);

    /**
     * 根据 ID 查询订单
     * @param id 订单 ID
     * @return 订单
     */
    Order getById(Long id);

    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单
     */
    Order getByOrderNo(String orderNo);

    /**
     * 查询订单详情（包含订单项）
     * @param orderNo 订单号
     * @return 订单
     */
    Order getDetail(String orderNo);

    /**
     * 分页查询用户订单
     * @param userId 用户 ID
     * @param current 当前页
     * @param size 每页大小
     * @param status 订单状态（可选）
     * @return 分页结果
     */
    Page<Order> listByUser(Long userId, Integer current, Integer size, Integer status);

    /**
     * 取消订单
     * @param userId 用户 ID
     * @param orderNo 订单号
     */
    void cancelOrder(Long userId, String orderNo);

    /**
     * 确认收货
     * @param userId 用户 ID
     * @param orderNo 订单号
     */
    void confirmReceive(Long userId, String orderNo);

    /**
     * 支付订单
     * @param userId 用户 ID
     * @param orderNo 订单号
     */
    void payOrder(Long userId, String orderNo);

    /**
     * 查询订单商品
     * @param orderNo 订单号
     * @return 订单商品列表
     */
    List<OrderItem> getOrderItems(String orderNo);
}
