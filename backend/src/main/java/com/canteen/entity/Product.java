// 商品表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
    @TableField("merchant_id")
    private Long merchantId;     // 商家ID
    @TableField("category_id")
    private Long categoryId;     // 分类ID
    private String name;         // 商品名称
    private String description;  // 商品描述
    @TableField("cover_image")
    private String coverImage;   // 封面图片
    @TableField("image_list")
    private String imageList;    // 图片列表（JSON）
    @TableField("original_price")
    private BigDecimal originalPrice; // 原价
    @TableField("current_price")
    private BigDecimal currentPrice;  // 现价
    private Integer stock;       // 库存
    @TableField("sales_count")
    private Integer salesCount;  // 销量
    private BigDecimal rating;   // 评分
    private Integer calories;    // 卡路里
    private BigDecimal protein;  // 蛋白质
    private BigDecimal fat;      // 脂肪
    private BigDecimal carbohydrate; // 碳水化合物
    @TableField("is_recommended")
    private Boolean isRecommended; // 是否推荐
    @TableField("is_hot")
    private Boolean isHot;       // 是否爆款
    @TableField("is_campus_special")
    private Boolean isCampusSpecial; // 是否校园专区
    private Integer status;      // 状态：0-下架，1-上架
    @TableField("sort_order")
    private Integer sortOrder;   // 排序
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}