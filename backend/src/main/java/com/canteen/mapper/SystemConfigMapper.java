// 系统配置数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 系统配置Mapper
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {
    // 根据配置类型查询配置
    List<SystemConfig> selectByConfigType(Integer configType);
    
    // 根据配置键查询配置
    SystemConfig selectByConfigKey(String configKey);
}