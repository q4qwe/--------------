// 商品表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品表实体类
 */
@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;             // 商品ID
    private Long merchantId;     // 商家ID
    private Long categoryId;     // 分类ID
    private String name;         // 商品名称
    private String description;  // 商品描述
    private String coverImage;   // 封面图片
    private String imageList;    // 图片列表（JSON）
    private BigDecimal originalPrice; // 原价
    private BigDecimal currentPrice;  // 现价
    private Integer stock;       // 库存
    private Integer salesCount;  // 销量
    private BigDecimal rating;   // 评分
    private Integer calories;    // 卡路里
    private BigDecimal protein;  // 蛋白质
    private BigDecimal fat;      // 脂肪
    private BigDecimal carbohydrate; // 碳水化合物
    private Boolean isRecommended; // 是否推荐
    private Boolean isHot;       // 是否爆款
    private Boolean isCampusSpecial; // 是否校园专区
    private Integer status;      // 状态：0-下架，1-上架
    private Integer sortOrder;   // 排序
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}