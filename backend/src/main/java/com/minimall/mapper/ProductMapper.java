package com.minimall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minimall.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Update("UPDATE products SET stock = stock - #{qty}, updated_at = NOW() WHERE id = #{id} AND stock >= #{qty}")
    int decrementStock(@Param("id") Integer id, @Param("qty") Integer qty);

    @Update("UPDATE products SET stock = stock + #{qty}, updated_at = NOW() WHERE id = #{id}")
    int incrementStock(@Param("id") Integer id, @Param("qty") Integer qty);

    @Update("UPDATE products SET stock = stock - #{qty}, updated_at = NOW() WHERE id = #{id}")
    int decrementStockUnchecked(@Param("id") Integer id, @Param("qty") Integer qty);
}
