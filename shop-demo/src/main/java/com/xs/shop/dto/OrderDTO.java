package com.xs.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单数据传输对象
 * @author xs
 * @since 2026-03-04
 */
@Data
public class OrderDTO {

    /**
     * 订单商品 ID 列表（从购物车选择）
     */
    private List<Long> cartItemIds;

    /**
     * 直接购买的商品 ID
     */
    private Long productId;

    /**
     * 直接购买的数量
     */
    private Integer quantity;

    /**
     * 收货人姓名
     */
    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过 50")
    private String receiverName;

    /**
     * 收货人电话
     */
    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    /**
     * 收货人地址
     */
    @NotBlank(message = "收货人地址不能为空")
    private String receiverAddress;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 运费
     */
    private BigDecimal freightAmount = BigDecimal.ZERO;
}
