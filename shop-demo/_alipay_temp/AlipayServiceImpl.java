package com.xs.shop.service.impl;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xs.shop.config.AlipayConfig;
import com.xs.shop.entity.Order;
import com.xs.shop.mapper.OrderMapper;
import com.xs.shop.service.AlipayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 支付宝服务实现类
 * @author xs
 * @since 2026-03-19
 */
@Slf4j
@Service
public class AlipayServiceImpl implements AlipayService {

    @Autowired
    private AlipayConfig alipayConfig;

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public String createH5PayForm(String orderNo, String amount, String subject) {
        log.info("创建支付宝 H5 支付：orderNo={}, amount={}, subject={}", orderNo, amount, subject);

        // 创建支付请求
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();

        // 设置同步回调地址
        request.setReturnUrl(alipayConfig.getReturnUrl());

        // 设置异步通知地址
        request.setNotifyUrl(alipayConfig.getNotifyUrl());

        // 构建业务参数
        String bizContent = String.format(
                "{\"out_trade_no\":\"%s\",\"total_amount\":\"%s\",\"subject\":\"%s\",\"product_code\":\"QUICK_WAP_WAY\"}",
                orderNo, amount, subject
        );
        request.setBizContent(bizContent);

        try {
            // 生成支付表单 HTML
            AlipayTradeWapPayResponse response = alipayClient.pageExecute(request);
            String formHtml = response.getBody();
            log.info("支付宝 H5 支付表单生成成功：orderNo={}", orderNo);
            return formHtml;
        } catch (AlipayApiException e) {
            log.error("创建支付宝 H5 支付失败：orderNo={}, error={}", orderNo, e.getMessage(), e);
            throw new RuntimeException("创建支付链接失败", e);
        }
    }

    @Override
    public boolean verifyNotifySign(Map<String, String> params) {
        try {
            // 使用支付宝 SDK 验证签名
            boolean signVerified = alipayClient.checkNotifySign(params);
            log.info("支付宝异步通知签名验证结果：{}", signVerified);
            return signVerified;
        } catch (AlipayApiException e) {
            log.error("支付宝异步通知签名验证失败：error={}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleNotify(Map<String, String> params) {
        log.info("收到支付宝异步通知：params={}", params);

        // 验证签名
        if (!verifyNotifySign(params)) {
            log.error("支付宝异步通知签名验证失败");
            return "failure";
        }

        // 获取回调参数
        String outTradeNo = params.get("out_trade_no");    // 商户订单号
        String tradeNo = params.get("trade_no");           // 支付宝交易号
        String tradeStatus = params.get("trade_status");   // 交易状态
        String totalAmount = params.get("total_amount");   // 交易金额

        log.info("异步通知解析：orderNo={}, tradeNo={}, status={}, amount={}",
                outTradeNo, tradeNo, tradeStatus, totalAmount);

        // 校验参数
        if (outTradeNo == null || tradeNo == null || tradeStatus == null || totalAmount == null) {
            log.error("异步通知参数不完整");
            return "failure";
        }

        // 查询订单
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getOrderNo, outTradeNo)
        );

        if (order == null) {
            log.error("订单不存在：orderNo={}", outTradeNo);
            return "failure";
        }

        // 只处理待支付状态的订单
        if (order.getStatus() != 0) {
            log.info("订单状态不是待支付，跳过处理：orderNo={}, status={}", outTradeNo, order.getStatus());
            return "success";
        }

        // 校验金额
        BigDecimal notifyAmount = new BigDecimal(totalAmount);
        if (order.getPayAmount().compareTo(notifyAmount) != 0) {
            log.error("订单金额不匹配：orderNo={}, orderAmount={}, notifyAmount={}",
                    outTradeNo, order.getPayAmount(), notifyAmount);
            return "failure";
        }

        // 检查交易状态
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus)) {
            log.info("交易状态不是最终状态：tradeStatus={}", tradeStatus);
            return "success";
        }

        // 更新订单状态
        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Order::getOrderNo, outTradeNo)
                .eq(Order::getStatus, 0)  // 确保只更新待支付订单
                .set(Order::getStatus, 1)  // 已支付
                .set(Order::getPaymentTime, LocalDateTime.now())
                .set(Order::getTradeNo, tradeNo)
                .set(Order::getPayType, 1); // 1-支付宝

        int updated = orderMapper.update(null, updateWrapper);
        if (updated == 0) {
            log.warn("订单更新失败，可能已被其他进程更新：orderNo={}", outTradeNo);
            return "success";
        }

        log.info("支付宝异步通知处理成功：orderNo={}, tradeNo={}", outTradeNo, tradeNo);
        return "success";
    }
}
