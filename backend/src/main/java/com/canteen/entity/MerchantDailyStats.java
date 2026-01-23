//商家日统计表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 商家日统计表实体
 */
@Data
@TableName("merchant_daily_stats")
public class MerchantDailyStats {
    @TableId(type = IdType.AUTO)
    private Long id;             // 统计ID
    private Long merchantId;     // 商家ID
    private LocalDate statDate;  // 统计日期
    private Integer orderCount;  // 订单数
    private BigDecimal orderAmount; // 订单金额
    private Integer productCount; // 商品销量
    private Integer customerCount; // 顾客数
    private BigDecimal avgRating; // 平均评分
    private Integer refundCount; // 退款数
    private BigDecimal refundAmount; // 退款金额
    private LocalDateTime createdAt;
}