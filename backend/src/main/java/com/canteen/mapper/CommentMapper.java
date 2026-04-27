//评论Mapper
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 评论Mapper
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    // 分页查询商家评论
    IPage<Comment> selectByMerchantId(Page<Comment> page, @Param("merchantId") Long merchantId);

    // 分页查询学生评论
    IPage<Comment> selectByStudentId(Page<Comment> page, @Param("studentId") Long studentId);

    // 分页查询订单商品评论
    IPage<Comment> selectByOrderItemId(Page<Comment> page, @Param("orderItemId") Long orderItemId);
}