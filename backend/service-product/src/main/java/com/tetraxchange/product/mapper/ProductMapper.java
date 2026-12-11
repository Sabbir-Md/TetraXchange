package com.tetraxchange.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}