//配送员表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配送员实体
 */
@Data
@TableName("delivery_person")
public class DeliveryPerson {
    @TableId(type = IdType.AUTO)
    private Long id;             // 配送员ID
    private String name;         // 配送员姓名
    private String phone;        // 联系电话
    private Integer status;      // 状态（1-空闲，2-忙碌，3-离线）
    private Double rating;       // 评分
    private Integer totalOrders; // 总订单数
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
