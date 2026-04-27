//评论业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.Comment;
import com.canteen.util.Result;

/**
 * 评论业务接口
 */
public interface CommentService extends IService<Comment> {
    // 提交评论
    Result<Comment> submitComment(Comment comment);

    // 分页查询商家评论
    Result<IPage<Comment>> getCommentByMerchantId(Long merchantId, Integer pageNum, Integer pageSize);

    // 分页查询学生评论
    Result<IPage<Comment>> getCommentByStudentId(Long studentId, Integer pageNum, Integer pageSize);

    // 商家回复评论
    Result<Boolean> replyComment(Long commentId, String replyContent);
}