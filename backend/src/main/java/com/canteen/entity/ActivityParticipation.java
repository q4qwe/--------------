// 活动参与表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动参与表实体类
 */
@Data
@TableName("activity_participation")
public class ActivityParticipation {
    @TableId(type = IdType.AUTO)
    private Long id;             // 参与ID
    private Long activityId;     // 活动ID
    private Long userId;         // 用户ID
    private Integer status;      // 参与状态：0-已报名，1-已完成，2-已取消
    private Integer score;       // 活动得分
    private String remarks;      // 备注
    private LocalDateTime joinTime; // 报名时间
    private LocalDateTime finishTime; // 完成时间
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}