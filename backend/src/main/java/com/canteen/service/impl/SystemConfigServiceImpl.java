// 系统配置业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.SystemConfig;
import com.canteen.mapper.SystemConfigMapper;
import com.canteen.service.SystemConfigService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统配置业务实现
 */
@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig> implements SystemConfigService {

    @Override
    public Result<List<SystemConfig>> getConfigByType(Integer configType) {
        List<SystemConfig> configs = baseMapper.selectByConfigType(configType);
        return Result.success(configs);
    }

    @Override
    public Result<String> getConfigValue(String configKey) {
        SystemConfig systemConfig = baseMapper.selectByConfigKey(configKey);
        if (systemConfig == null || systemConfig.getStatus() == 0) {
            return Result.notFound("配置不存在或已禁用");
        }
        return Result.success(systemConfig.getConfigValue());
    }

    @Override
    @Transactional
    public Result<Boolean> updateConfigValue(String configKey, String configValue) {
        SystemConfig systemConfig = baseMapper.selectByConfigKey(configKey);
        if (systemConfig == null) {
            return Result.notFound("配置不存在");
        }
        systemConfig.setConfigValue(configValue);
        systemConfig.setUpdatedAt(LocalDateTime.now());
        boolean updated = updateById(systemConfig);
        return Result.success(updated);
    }

    @Override
    @Transactional
    public Result<SystemConfig> saveOrUpdateConfig(SystemConfig systemConfig) {
        // 如果是更新操作，检查配置是否存在
        if (systemConfig.getId() != null) {
            SystemConfig existingConfig = getById(systemConfig.getId());
            if (existingConfig == null) {
                return Result.notFound("配置不存在");
            }
        } else {
            // 如果是新增操作，检查配置键是否已存在
            SystemConfig existingConfig = baseMapper.selectByConfigKey(systemConfig.getConfigKey());
            if (existingConfig != null) {
                return Result.error("配置键已存在");
            }
            systemConfig.setCreatedAt(LocalDateTime.now());
        }
        systemConfig.setUpdatedAt(LocalDateTime.now());
        boolean saved = saveOrUpdate(systemConfig);
        if (saved) {
            return Result.success(systemConfig);
        } else {
            return Result.error("保存配置失败");
        }
    }

    @Override
    @Transactional
    public Result<Boolean> batchUpdateConfig(List<SystemConfig> systemConfigs) {
        for (SystemConfig config : systemConfigs) {
            config.setUpdatedAt(LocalDateTime.now());
        }
        boolean updated = updateBatchById(systemConfigs);
        return Result.success(updated);
    }

    @Override
    public Result<List<SystemConfig>> getAllConfigs() {
        List<SystemConfig> configs = list();
        return Result.success(configs);
    }
}