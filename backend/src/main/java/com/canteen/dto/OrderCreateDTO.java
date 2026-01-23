//创建订单
package com.canteen.dto;

import com.canteen.entity.OrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 创建订单入参DTO
 */
@Data
public class OrderCreateDTO {
    private Long studentId;      // 学生ID
    private Long merchantId;     // 商家ID
    private BigDecimal totalAmount; // 总金额
    private BigDecimal discountAmount; // 优惠金额
    private BigDecimal deliveryFee; // 配送费
    private BigDecimal actualAmount; // 实付金额
    private String deliveryAddress; // 配送地址
    private String contactName;  // 联系人
    private String contactPhone; // 联系电话
    private LocalDateTime deliveryTime; // 期望送达时间
    private String orderNotes;   // 订单备注
    private Integer paymentMethod; // 支付方式
    private List<OrderItem> orderItems; // 订单项列表
}