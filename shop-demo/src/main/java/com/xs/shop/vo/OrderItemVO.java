package com.xs.shop.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品视图对象
 * @author xs
 * @since 2026-03-04
 */
@Data
public class OrderItemVO {

    /**
     * 订单商品 ID
     */
    private Long id;

    /**
     * 订单 ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 商品 ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品图片
     */
    private String productImage;

    /**
     * 商品单价
     */
    private BigDecimal productPrice;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 商品总价
     */
    private BigDecimal totalPrice;
}
