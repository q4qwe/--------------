// 用户积分表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户积分表实体类
 */
@Data
@TableName("user_points")
public class UserPoints {
    @TableId(type = IdType.AUTO)
    private Long id;             // 记录ID
    private Long userId;         // 用户ID
    private Integer points;      // 积分变动数量
    private Integer totalPoints; // 变动后总积分
    private String type;         // 积分类型：1-签到，2-消费，3-兑换，4-活动奖励
    private String source;       // 积分来源/去向
    private Long relatedId;      // 关联ID（如订单ID、活动ID等）
    private LocalDateTime createdAt; // 创建时间
}