// 系统配置业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.SystemConfig;
import com.canteen.util.Result;

import java.util.List;

/**
 * 系统配置业务接口
 */
public interface SystemConfigService extends IService<SystemConfig> {
    // 根据配置类型查询配置列表
    Result<List<SystemConfig>> getConfigByType(Integer configType);
    
    // 根据配置键查询配置值
    Result<String> getConfigValue(String configKey);
    
    // 更新配置值
    Result<Boolean> updateConfigValue(String configKey, String configValue);
    
    // 添加或更新配置
    Result<SystemConfig> saveOrUpdateConfig(SystemConfig systemConfig);
    
    // 批量更新配置
    Result<Boolean> batchUpdateConfig(List<SystemConfig> systemConfigs);
    
    // 获取所有配置
    Result<List<SystemConfig>> getAllConfigs();
}