// 优惠券表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券表实体类
 */
@Data
@TableName("coupon")
public class Coupon {
    @TableId(type = IdType.AUTO)
    private Long id;             // 优惠券ID
    private Long merchantId;     // 商家ID（0表示平台优惠券）
    private String name;         // 优惠券名称
    private String description;  // 优惠券描述
    private Integer type;        // 优惠券类型：1-满减券，2-折扣券，3-固定金额券
    private BigDecimal minOrderAmount; // 最低使用金额
    private BigDecimal discountAmount; // 优惠金额
    private Integer discountPercent; // 折扣百分比（100表示原价，90表示9折）
    private Integer totalCount;  // 总数量
    private Integer remainingCount; // 剩余数量
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime;   // 结束时间
    private Integer status;      // 状态：0-未开始，1-进行中，2-已结束，3-已停用
    private Integer useScope;    // 使用范围：1-全场通用，2-指定商品，3-指定分类
    private Integer limitPerUser; // 每人限领数量
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}