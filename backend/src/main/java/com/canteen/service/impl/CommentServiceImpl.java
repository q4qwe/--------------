//评论业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Comment;
import com.canteen.entity.Order;
import com.canteen.exception.BusinessException;
import com.canteen.mapper.CommentMapper;
import com.canteen.service.CommentService;
import com.canteen.service.OrderService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 评论业务实现
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final OrderService orderService;

    public CommentServiceImpl(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public Result<Comment> submitComment(Comment comment) {
        // 校验参数
        if (comment.getStudentId() == null || comment.getOrderId() == null) {
            return Result.badRequest("学生ID、订单ID不能为空");
        }
        if (comment.getRating() == null || comment.getRating() < 1 || comment.getRating() > 5) {
            return Result.badRequest("评分必须为1-5分");
        }
        
        // 从订单获取merchantId
        if (comment.getMerchantId() == null) {
            Result<Order> orderResult = orderService.getOrderById(comment.getOrderId());
            if (orderResult.getCode() == 200 && orderResult.getData() != null) {
                comment.setMerchantId(orderResult.getData().getMerchantId());
            } else {
                return Result.badRequest("订单不存在或获取失败");
            }
        }
        
        // 检查是否已评论（一个订单项只能评论一次）
        if (comment.getOrderItemId() != null) {
            LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Comment::getOrderItemId, comment.getOrderItemId());
            if (count(wrapper) > 0) {
                return Result.error("该商品已评论，请勿重复提交");
            }
        }
        // 设置默认值
        comment.setStatus(1); // 显示
        comment.setIsAnonymous(comment.getIsAnonymous() == null ? false : comment.getIsAnonymous());
        comment.setLikeCount(0);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        // 保存评论
        boolean save = save(comment);
        if (save) {
            return Result.success(comment);
        } else {
            return Result.error("提交评论失败");
        }
    }

    @Override
    public Result<IPage<Comment>> getCommentByMerchantId(Long merchantId, Integer pageNum, Integer pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        IPage<Comment> commentIPage = baseMapper.selectByMerchantId(page, merchantId);
        return Result.success(commentIPage);
    }

    @Override
    public Result<IPage<Comment>> getCommentByStudentId(Long studentId, Integer pageNum, Integer pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        IPage<Comment> commentIPage = baseMapper.selectByStudentId(page, studentId);
        return Result.success(commentIPage);
    }

    @Override
    public Result<Boolean> replyComment(Long commentId, String replyContent) {
        Comment comment = getById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        comment.setMerchantReply(replyContent);
        comment.setReplyTime(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        boolean update = updateById(comment);
        return Result.success(update);
    }
}