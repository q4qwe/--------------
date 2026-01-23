// 支付记录表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录表实体类
 */
@Data
@TableName("payment_record")
public class PaymentRecord {
    @TableId(type = IdType.AUTO)
    private Long id;             // 记录ID
    private String orderNo;      // 订单号
    private Long orderId;        // 订单ID
    private Long userId;         // 用户ID
    private BigDecimal amount;   // 支付金额
    private Integer paymentMethod; // 支付方式
    private String transactionId; // 第三方交易ID
    private Integer status;      // 支付状态：0-待支付，1-已支付，2-支付失败，3-已退款
    private String payUrl;       // 支付链接
    private String payParams;    // 支付参数
    private String callbackData; // 回调数据
    private LocalDateTime paymentTime; // 支付时间
    private LocalDateTime callbackTime; // 回调时间
    private String failReason;   // 失败原因
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}