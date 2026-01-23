// 举报记录表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 举报记录表实体类
 */
@Data
@TableName("report_record")
public class ReportRecord {
    @TableId(type = IdType.AUTO)
    private Long id;             // 举报ID
    private Long reporterId;     // 举报人ID
    private Long targetId;       // 被举报对象ID
    private Integer targetType;  // 被举报对象类型：1-评论，2-商家，3-用户，4-菜品
    private Integer reportType;  // 举报类型：1-虚假宣传，2-食品问题，3-服务态度，4-违规内容，5-其他
    private String reportContent; // 举报内容
    private String evidence;     // 证据（JSON格式）
    private Integer status;      // 处理状态：0-待处理，1-已处理，2-已忽略
    private String processingResult; // 处理结果
    private Long processorId;    // 处理人ID
    private LocalDateTime reportTime; // 举报时间
    private LocalDateTime processTime; // 处理时间
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}