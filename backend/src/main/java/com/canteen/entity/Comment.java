//评论表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论表实体
 */
@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;             // 评论ID
    private Long studentId;      // 学生ID
    private Long merchantId;     // 商家ID
    private Long orderId;        // 订单ID
    private Long orderItemId;    // 订单商品ID
    private Integer rating;      // 评分(1-5)
    private String content;      // 评论内容
    private String imageList;    // 图片列表(JSON数组)
    private Integer tasteRating; // 口味评分
    private Integer packageRating; // 包装评分
    private Integer deliveryRating; // 配送评分
    private String merchantReply; // 商家回复
    private LocalDateTime replyTime; // 回复时间
    private Boolean isAnonymous; // 是否匿名
    private Integer likeCount;   // 点赞数
    private Integer status;      // 状态: 0-隐藏, 1-显示
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}