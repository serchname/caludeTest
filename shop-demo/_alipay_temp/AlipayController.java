package com.xs.shop.controller;

import com.xs.shop.entity.Order;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.service.AlipayService;
import com.xs.shop.service.OrderService;
import com.xs.shop.vo.Result;
import com.xs.shop.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝控制器
 * 处理支付宝支付相关请求
 * @author xs
 * @since 2026-03-19
 */
@Slf4j
@RestController
@RequestMapping("/api/alipay")
public class AlipayController {

    @Autowired
    private AlipayService alipayService;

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
     * 创建支付宝 H5 支付
     * 返回支付表单 HTML
     */
    @GetMapping("/trade/{orderNo}")
    public Result<String> createTrade(@PathVariable String orderNo, HttpSession session) {
        UserVO user = getCurrentUser(session);

        // 查询订单
        Order order = orderService.getByOrderNo(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }

        // 验证订单归属
        if (!order.getUserId().equals(user.getId())) {
            return Result.error("无权操作此订单");
        }

        // 检查订单状态
        if (order.getStatus() != 0) {
            return Result.error("订单状态不正确，只有待支付订单可以支付");
        }

        try {
            // 创建 H5 支付表单
            String subject = "订单支付：" + orderNo;
            String amount = order.getPayAmount().toString();
            String formHtml = alipayService.createH5PayForm(orderNo, amount, subject);

            log.info("支付宝 H5 支付表单生成：orderNo={}", orderNo);
            return Result.success(formHtml);
        } catch (Exception e) {
            log.error("创建支付宝支付失败：orderNo={}, error={}", orderNo, e.getMessage(), e);
            return Result.error("创建支付链接失败：" + e.getMessage());
        }
    }

    /**
     * 支付宝同步回调
     * 支付成功后跳转到结果页面
     */
    @GetMapping("/return")
    public RedirectView returnUrl(HttpServletRequest request) {
        log.info("收到支付宝同步回调");

        // 获取回调参数
        Map<String, String> params = getRequestParams(request);
        String outTradeNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");

        log.info("同步回调：orderNo={}, tradeNo={}", outTradeNo, tradeNo);

        // 跳转到支付结果页面
        RedirectView redirectView = new RedirectView();
        if (outTradeNo != null) {
            redirectView.setUrl("/order/result?orderNo=" + outTradeNo);
        } else {
            redirectView.setUrl("/order/result");
        }

        return redirectView;
    }

    /**
     * 支付宝异步回调
     * 更新订单状态
     */
    @PostMapping("/notify")
    public String notifyUrl(HttpServletRequest request) {
        log.info("收到支付宝异步回调");

        // 获取回调参数
        Map<String, String> params = getRequestParams(request);

        try {
            // 处理异步通知
            String result = alipayService.handleNotify(params);
            log.info("异步通知处理结果：{}", result);
            return result;
        } catch (Exception e) {
            log.error("处理异步通知异常：error={}", e.getMessage(), e);
            return "failure";
        }
    }

    /**
     * 获取请求参数
     */
    private Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> parameterMap = request.getParameterMap();

        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            String key = entry.getKey();
            String[] values = entry.getValue();
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        }

        return params;
    }
}
