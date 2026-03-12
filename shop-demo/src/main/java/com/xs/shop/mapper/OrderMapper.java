package com.xs.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xs.shop.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单 Mapper 接口
 * @author xs
 * @since 2026-03-04
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

}
