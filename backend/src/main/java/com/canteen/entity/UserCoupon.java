// 用户优惠券关联表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户优惠券关联表实体类
 */
@Data
@TableName("user_coupon")
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;             // 记录ID
    private Long userId;         // 用户ID
    private Long couponId;       // 优惠券ID
    private LocalDateTime obtainTime; // 领取时间
    private LocalDateTime useTime;    // 使用时间
    private Long orderId;        // 关联订单ID
    private Integer status;      // 状态：0-未使用，1-已使用，2-已过期，3-已失效
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}