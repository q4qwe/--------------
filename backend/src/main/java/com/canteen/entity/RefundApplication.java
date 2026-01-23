// 退款申请表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款申请表实体类
 */
@Data
@TableName("refund_application")
public class RefundApplication {
    @TableId(type = IdType.AUTO)
    private Long id;             // 退款ID
    private String orderNo;      // 订单号
    private Long orderId;        // 订单ID
    private Long userId;         // 用户ID
    private Long merchantId;     // 商家ID
    private BigDecimal refundAmount; // 退款金额
    private String refundReason; // 退款原因
    private String refundType;   // 退款类型：1-全额退款，2-部分退款
    private Integer status;      // 退款状态：0-待处理，1-已同意，2-已拒绝，3-已退款
    private String rejectionReason; // 拒绝原因
    private LocalDateTime applyTime; // 申请时间
    private LocalDateTime handleTime; // 处理时间
    private Long handlerId;      // 处理人ID
    private String refundNo;     // 退款单号
    private String transactionId; // 第三方交易ID
    private LocalDateTime refundTime; // 退款时间
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}