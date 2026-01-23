//订单商品表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品表实体
 */
@Data
@TableName("order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;             // 订单项ID
    private Long orderId;        // 订单ID
    private Long productId;      // 商品ID
    private String productName;  // 商品名称
    private String productImage; // 商品图片
    private String specInfo;     // 规格信息(JSON)
    private Integer quantity;    // 数量
    private BigDecimal unitPrice; // 单价
    private BigDecimal totalPrice; // 总价
    private Integer rating;      // 评分(1-5)
    private String ratingComment; // 评价内容
}