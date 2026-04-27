//评论模块接口
package com.canteen.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.canteen.dto.ReplyCommentDTO;
import com.canteen.entity.Comment;
import com.canteen.service.CommentService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 评论接口控制器
 * 接口前缀：/comment（最终路径：/api/comment）
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * 提交评论
     * POST /api/comment
     * 请求体：{
     *   "studentId": 1,
     *   "merchantId": 1,
     *   "orderId": 1,
     *   "orderItemId": 1,
     *   "rating": 5,
     *   "content": "味道很好",
     *   "tasteRating": 5,
     *   "packageRating": 5,
     *   "deliveryRating": 5,
     *   "isAnonymous": false
     * }
     */
    @PostMapping
    public Result<Comment> submitComment(@RequestBody Comment comment) {
        return commentService.submitComment(comment);
    }

    /**
     * 分页查询商家评论
     * GET /api/comment/merchant/{merchantId}?pageNum=1&pageSize=10
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<IPage<Comment>> getCommentByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return commentService.getCommentByMerchantId(merchantId, pageNum, pageSize);
    }

    /**
     * 分页查询学生评论
     * GET /api/comment/student?studentId=1&pageNum=1&pageSize=10
     */
    @GetMapping("/student")
    public Result<IPage<Comment>> getCommentByStudentId(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return commentService.getCommentByStudentId(studentId, pageNum, pageSize);
    }

    /**
     * 商家回复评论
     * PUT /api/comment/reply/{commentId}
     * 请求体：{"replyContent":"感谢您的好评！"}
     */
    @PutMapping("/reply/{commentId}")
    public Result<Boolean> replyComment(
            @PathVariable Long commentId,
            @RequestBody ReplyCommentDTO replyDTO
    ) {
        return commentService.replyComment(commentId, replyDTO.getReplyContent());
    }
}