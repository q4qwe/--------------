//商家信息表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家信息表实体
 */
@Data
@TableName("merchant_info")
public class MerchantInfo {
    @TableId(type = IdType.AUTO)
    private Long id;             // 商家ID
    private Long userId;         // 关联用户ID
    private String shopName;     // 店铺名称
    private String shopLogo;     // 店铺logo
    private String shopAddress;  // 店铺地址
    private String shopIntro;    // 店铺介绍
    private String contactPerson;// 联系人
    private String contactPhone; // 联系电话
    private String businessHours;// 营业时间
    private Integer shopStatus;  // 店铺状态: 0-休息, 1-营业, 2-暂停
    private BigDecimal averageRating; // 平均评分
    private Integer monthSales;  // 月销量
    private BigDecimal deliveryFee; // 配送费
    private BigDecimal minOrderAmount; // 起送价
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}