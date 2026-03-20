package com.xs.shop.service;

/**
 * 支付宝服务接口
 * @author xs
 * @since 2026-03-19
 */
public interface AlipayService {

    /**
     * 创建支付宝 H5 支付链接
     * @param orderNo 订单号
     * @param amount 支付金额
     * @param subject 订单标题
     * @return H5 支付表单 HTML
     */
    String createH5PayForm(String orderNo, String amount, String subject);

    /**
     * 验证支付宝异步通知签名
     * @param params 异步通知参数
     * @return 验证结果
     */
    boolean verifyNotifySign(java.util.Map<String, String> params);

    /**
     * 处理支付宝异步通知
     * @param params 异步通知参数
     * @return 处理结果（SUCCESS 或 FAIL）
     */
    String handleNotify(java.util.Map<String, String> params);
}
