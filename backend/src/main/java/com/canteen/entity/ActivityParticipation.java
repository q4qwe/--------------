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
    private Long studentId;      // 学生ID
    private LocalDateTime joinedAt; // 报名时间
}