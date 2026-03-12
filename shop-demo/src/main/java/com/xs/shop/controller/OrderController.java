package com.xs.shop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.dto.OrderDTO;
import com.xs.shop.entity.Order;
import com.xs.shop.entity.OrderItem;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.service.OrderService;
import com.xs.shop.vo.OrderItemVO;
import com.xs.shop.vo.OrderVO;
import com.xs.shop.vo.Result;
import com.xs.shop.vo.UserVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单控制器
 * @author xs
 * @since 2026-03-04
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 获取当前登录用户
     */
    private UserVO getCurrentUser(HttpSession session) {
        UserVO user = (UserVO) session.getAttribute("currentUser");
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        return user;
    }

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<String> create(@RequestBody OrderDTO dto, HttpSession session) {
        UserVO user = getCurrentUser(session);
        String orderNo = orderService.createOrder(user.getId(), dto);
        return Result.success(orderNo);
    }

    /**
     * 订单列表
     */
    @GetMapping("/list")
    public Result<Page<OrderVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            HttpSession session) {
        UserVO user = getCurrentUser(session);
        Page<Order> page = orderService.listByUser(user.getId(), current, size, status);

        Page<OrderVO> result = new Page<>();
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());

        List<OrderVO> records = new ArrayList<>();
        for (Order order : page.getRecords()) {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);
            records.add(vo);
        }
        result.setRecords(records);

        return Result.success(result);
    }

    /**
     * 订单详情
     */
    @GetMapping("/{orderNo}")
    public Result<OrderVO> detail(@PathVariable String orderNo, HttpSession session) {
        getCurrentUser(session);
        Order order = orderService.getByOrderNo(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }

        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        List<OrderItem> items = orderService.getOrderItems(orderNo);
        List<OrderItemVO> itemVOs = new ArrayList<>();
        for (OrderItem item : items) {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            itemVOs.add(itemVO);
        }
        vo.setItems(itemVOs);

        return Result.success(vo);
    }

    /**
     * 取消订单
     */
    @PostMapping("/{orderNo}/cancel")
    public Result<Void> cancel(@PathVariable String orderNo, HttpSession session) {
        UserVO user = getCurrentUser(session);
        orderService.cancelOrder(user.getId(), orderNo);
        return Result.success();
    }

    /**
     * 支付订单
     */
    @PostMapping("/{orderNo}/pay")
    public Result<Void> pay(@PathVariable String orderNo, HttpSession session) {
        UserVO user = getCurrentUser(session);
        orderService.payOrder(user.getId(), orderNo);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @PostMapping("/{orderNo}/confirm")
    public Result<Void> confirm(@PathVariable String orderNo, HttpSession session) {
        UserVO user = getCurrentUser(session);
        orderService.confirmReceive(user.getId(), orderNo);
        return Result.success();
    }
}
