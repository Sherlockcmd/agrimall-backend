package com.agrimall.mapper;

import com.agrimall.entity.Comment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.id, c.product_id, c.user_id, c.content, c.rating, c.create_time, "
            + "COALESCE(NULLIF(TRIM(u.nickname), ''), u.username) AS username "
            + "FROM `comment` c LEFT JOIN `user` u ON u.id = c.user_id "
            + "WHERE c.product_id = #{productId} ORDER BY c.create_time DESC")
    List<Comment> selectByProductId(@Param("productId") Long productId);

    @Select("SELECT c.id, c.product_id, c.user_id, c.content, c.rating, c.create_time, "
            + "COALESCE(NULLIF(TRIM(u.nickname), ''), u.username) AS username "
            + "FROM `comment` c LEFT JOIN `user` u ON u.id = c.user_id "
            + "WHERE c.product_id = #{productId} ORDER BY c.create_time DESC LIMIT 3")
    List<Comment> selectRecentByProductId(@Param("productId") Long productId);
}
