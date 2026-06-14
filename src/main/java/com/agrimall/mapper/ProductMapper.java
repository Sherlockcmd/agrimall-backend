package com.agrimall.mapper;

import com.agrimall.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Select("<script>"
            + "SELECT * FROM product WHERE 1 = 1 "
            + "<if test='categoryId != null'> AND category_id = #{categoryId} </if>"
            + "<if test='keyword != null'> AND (title LIKE CONCAT('%', #{keyword}, '%') "
            + " OR description LIKE CONCAT('%', #{keyword}, '%')) </if>"
            + "<if test='status != null'> AND status = #{status} </if>"
            + "<choose>"
            + "<when test=\"orderBy == 'price_asc'\"> ORDER BY price ASC </when>"
            + "<when test=\"orderBy == 'price_desc'\"> ORDER BY price DESC </when>"
            + "<otherwise> ORDER BY create_time DESC </otherwise>"
            + "</choose>"
            + "</script>")
    IPage<Product> selectProductPage(
            Page<Product> page,
            @Param("categoryId") Integer categoryId,
            @Param("keyword") String keyword,
            @Param("status") Integer status,
            @Param("orderBy") String orderBy);
}
