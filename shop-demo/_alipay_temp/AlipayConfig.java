package com.xs.shop.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 支付宝配置类
 * @author xs
 * @since 2026-03-19
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {

    /**
     * 应用 ID
     */
    private String appId;

    /**
     * 应用私钥
     */
    private String privateKey;

    /**
     * 支付宝公钥
     */
    private String alipayPublicKey;

    /**
     * 网关地址
     */
    private String gatewayUrl;

    /**
     * 签名类型
     */
    private String signType;

    /**
     * 同步回调地址
     */
    private String returnUrl;

    /**
     * 异步回调地址
     */
    private String notifyUrl;

    /**
     * 创建支付宝客户端
     * @return AlipayClient
     */
    @Bean
    public AlipayClient alipayClient() {
        return new DefaultAlipayClient(
                gatewayUrl,
                appId,
                privateKey,
                "JSON",
                "UTF-8",
                alipayPublicKey,
                signType
        );
    }
}
