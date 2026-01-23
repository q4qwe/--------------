//商品排行榜表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 商品排行榜实体
 */
@Data
@TableName("product_ranking")
public class ProductRanking {
    @TableId(type = IdType.AUTO)
    private Long id;             // 排行ID
    private Long productId;      // 商品ID
    private Integer rankingType; // 排行类型（1-日，2-周，3-月，4-总）
    private Integer rank;        // 排名
    private Integer salesCount;  // 销量
    private BigDecimal ratingScore; // 评分
    private LocalDate calculateDate; // 计算日期
    private LocalDateTime createdAt;
}
