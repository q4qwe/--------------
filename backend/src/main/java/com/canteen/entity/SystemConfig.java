// 系统配置表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置表实体类
 */
@Data
@TableName("system_config")
public class SystemConfig {
    @TableId(type = IdType.AUTO)
    private Long id;             // 配置ID
    private String configKey;    // 配置键
    private String configValue;   // 配置值
    private String configName;    // 配置名称
    private String configDesc;    // 配置描述
    private Integer status;      // 状态：0-禁用，1-启用
    private Integer configType;   // 配置类型：1-基础配置，2-支付配置，3-营销配置，4-安全配置
    private Integer sortOrder;   // 排序
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
}