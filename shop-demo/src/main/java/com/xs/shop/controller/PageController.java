package com.xs.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 页面路由控制器
 * @author xs
 * @since 2026-03-04
 */
@Controller
public class PageController {

    /**
     * 首页
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * 登录页
     */
    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    /**
     * 注册页
     */
    @GetMapping("/register")
    public String register() {
        return "user/register";
    }

    /**
     * 个人中心页
     */
    @GetMapping("/profile")
    public String profile() {
        return "user/profile";
    }

    /**
     * 商品列表页
     */
    @GetMapping("/product/list")
    public String productList() {
        return "product/list";
    }

    /**
     * 商品详情页
     */
    @GetMapping("/product/detail")
    public String productDetail() {
        return "product/detail";
    }

    /**
     * 购物车页
     */
    @GetMapping("/cart")
    public String cart() {
        return "cart/index";
    }

    /**
     * 订单列表页
     */
    @GetMapping("/order/list")
    public String orderList() {
        return "order/list";
    }

    /**
     * 订单详情页
     */
    @GetMapping("/order/detail")
    public String orderDetail() {
        return "order/detail";
    }

    /**
     * 创建订单页
     */
    @GetMapping("/order/create")
    public String orderCreate() {
        return "order/create";
    }

    /**
     * 支付结果页
     */
    @GetMapping("/order/result")
    public String orderResult() {
        return "order/result";
    }
}
