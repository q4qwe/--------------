// 满减活动表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 满减活动表实体类
 */
@Data
@TableName("full_reduction_activity")
public class FullReductionActivity {
    @TableId(type = IdType.AUTO)
    private Long id;             // 活动ID
    private Long merchantId;     // 商家ID（0表示平台活动）
    private String name;         // 活动名称
    private String description;  // 活动描述
    private String rules;        // 满减规则（JSON格式，如[{"minAmount":100,"reductionAmount":10},{"minAmount":200,"reductionAmount":30}]）
    private Integer useScope;    // 使用范围：1-全场通用，2-指定商品，3-指定分类
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime;   // 结束时间
    private Integer status;      // 状态：0-未开始，1-进行中，2-已结束，3-已停用
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}