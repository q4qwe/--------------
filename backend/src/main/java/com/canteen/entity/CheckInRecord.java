// 打卡记录表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡记录表实体类
 */
@Data
@TableName("check_in_record")
public class CheckInRecord {
    @TableId(type = IdType.AUTO)
    private Long id;             // 打卡ID
    private Long userId;         // 用户ID
    private LocalDate checkInDate; // 打卡日期
    private LocalDateTime checkInTime; // 打卡时间
    private Integer checkInType; // 打卡类型：1-早餐，2-午餐，3-晚餐，4-其他
    private Integer pointsEarned; // 获得积分
    private Integer streakDays;  // 连续打卡天数
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}