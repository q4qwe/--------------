// 对账单记录表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对账单记录表实体类
 */
@Data
@TableName("reconciliation_record")
public class ReconciliationRecord {
    @TableId(type = IdType.AUTO)
    private Long id;             // 对账ID
    private LocalDate reconciliationDate; // 对账日期
    private Integer totalOrders; // 总订单数
    private Integer successOrders; // 成功订单数
    private Integer failOrders;  // 失败订单数
    private BigDecimal totalAmount; // 总金额
    private BigDecimal successAmount; // 成功金额
    private BigDecimal failAmount; // 失败金额
    private Integer status;      // 对账状态：0-待对账，1-对账成功，2-对账失败，3-部分成功
    private String remark;       // 备注
    private String diffDetails;  // 差异详情（JSON格式）
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}