//商品销售统计表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 商品销售统计表实体
 */
@Data
@TableName("product_sales_stats")
public class ProductSalesStats {
    @TableId(type = IdType.AUTO)
    private Long id;             // 统计ID
    private Long merchantId;     // 商家ID
    private Long productId;      // 商品ID
    private LocalDate statDate;  // 统计日期
    private Integer salesCount;  // 销售数量
    private BigDecimal salesAmount; // 销售金额
    private Integer refundCount; // 退款数量
    private BigDecimal avgRating; // 平均评分
}