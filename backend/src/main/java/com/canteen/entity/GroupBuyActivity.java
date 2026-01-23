// 拼团活动表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团活动表实体类
 */
@Data
@TableName("group_buy_activity")
public class GroupBuyActivity {
    @TableId(type = IdType.AUTO)
    private Long id;             // 活动ID
    private Long merchantId;     // 商家ID
    private Long productId;      // 商品ID
    private String name;         // 活动名称
    private String description;  // 活动描述
    private BigDecimal originalPrice; // 原价
    private BigDecimal groupPrice;    // 拼团价
    private Integer minGroupSize; // 最小成团人数
    private Integer maxGroupSize; // 最大成团人数
    private Integer duration;    // 拼团时长（分钟）
    private Integer totalStock;  // 总库存
    private Integer soldCount;   // 已售数量
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime;   // 结束时间
    private Integer status;      // 状态：0-未开始，1-进行中，2-已结束，3-已停用
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}