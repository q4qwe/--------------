//校园活动表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 校园活动表实体类
 */
@Data
@TableName("campus_activity")
public class CampusActivity {
    @TableId(type = IdType.AUTO)
    private Long id;             // 活动ID
    private String title;        // 活动标题
    private String description;  // 活动描述
    private String coverImage;   // 封面图片
    private String activityType; // 活动类型
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime;   // 结束时间
    private String organizer;    // 举办方
    private String location;     // 活动地点
    private Integer participantLimit; // 参与人数限制
    private Integer currentParticipants; // 当前参与人数
    private Integer status;      // 状态: 0-结束, 1-进行中, 2-未开始
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}