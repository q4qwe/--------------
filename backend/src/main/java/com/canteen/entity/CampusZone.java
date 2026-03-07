package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 校园专区表实体类
 */
@Data
@TableName("campus_zone")
public class CampusZone {
    @TableId(type = IdType.AUTO)
    private Long id;             // 专区ID
    private String zoneName;     // 专区名称
    private String coverImage;   // 专区封面
    private String description;  // 专区描述
    private String merchantIds;  // 关联商家ID（JSON数组）
    private String category;     // 分类（对应前端分类ID）
    private Integer sortOrder;   // 排序
    private Integer status;      // 状态: 0-隐藏,1-显示
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}
