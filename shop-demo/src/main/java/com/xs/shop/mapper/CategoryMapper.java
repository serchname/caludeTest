package com.xs.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xs.shop.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类 Mapper 接口
 * @author xs
 * @since 2026-03-04
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

}
