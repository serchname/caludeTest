package com.xs.shop.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车项视图对象
 * @author xs
 * @since 2026-03-04
 */
@Data
public class CartItemVO {

    /**
     * 购物车项 ID
     */
    private Long id;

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
     * 数量
     */
    private Integer quantity;

    /**
     * 总价
     */
    private BigDecimal totalPrice;

    /**
     * 是否选中
     */
    private Integer checked;

    /**
     * 商品库存
     */
    private Integer stock;
}
