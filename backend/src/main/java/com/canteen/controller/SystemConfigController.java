// 系统配置相关接口
package com.canteen.controller;

import com.canteen.annotation.RequiresPermission;
import com.canteen.entity.SystemConfig;
import com.canteen.service.SystemConfigService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统配置控制器
 * 接口前缀：/api/config
 */
@RestController
@RequestMapping("/config")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    // 构造器注入
    public SystemConfigController(SystemConfigService systemConfigService) {
        this.systemConfigService = systemConfigService;
    }

    /**
     * 根据配置类型查询配置列表
     * GET /api/config/type/{configType}
     */
    @GetMapping("/type/{configType}")
    @RequiresPermission(userTypes = {3}, requireLogin = true)
    public Result<List<SystemConfig>> getConfigByType(@PathVariable Integer configType) {
        return systemConfigService.getConfigByType(configType);
    }

    /**
     * 根据配置键查询配置值
     * GET /api/config/value/{configKey}
     */
    @GetMapping("/value/{configKey}")
    @RequiresPermission(userTypes = {1, 2, 3}, requireLogin = true)
    public Result<String> getConfigValue(@PathVariable String configKey) {
        return systemConfigService.getConfigValue(configKey);
    }

    /**
     * 添加或更新配置
     * POST /api/config
     */
    @PostMapping
    @RequiresPermission(userTypes = {3}, requireLogin = true)
    public Result<SystemConfig> saveOrUpdateConfig(@RequestBody SystemConfig systemConfig) {
        return systemConfigService.saveOrUpdateConfig(systemConfig);
    }

    /**
     * 更新配置值
     * PUT /api/config/value
     * 请求体：{"configKey": "key", "configValue": "value"}
     */
    @PutMapping("/value")
    @RequiresPermission(userTypes = {3}, requireLogin = true)
    public Result<Boolean> updateConfigValue(@RequestBody ConfigValueDTO configValueDTO) {
        return systemConfigService.updateConfigValue(configValueDTO.getConfigKey(), configValueDTO.getConfigValue());
    }

    /**
     * 批量更新配置
     * PUT /api/config/batch
     * 请求体：[{"id": 1, "configValue": "value"}, ...]
     */
    @PutMapping("/batch")
    @RequiresPermission(userTypes = {3}, requireLogin = true)
    public Result<Boolean> batchUpdateConfig(@RequestBody List<SystemConfig> systemConfigs) {
        return systemConfigService.batchUpdateConfig(systemConfigs);
    }

    /**
     * 获取所有配置
     * GET /api/config/all
     */
    @GetMapping("/all")
    @RequiresPermission(userTypes = {3}, requireLogin = true)
    public Result<List<SystemConfig>> getAllConfigs() {
        return systemConfigService.getAllConfigs();
    }

    // 内部静态类，用于接收请求参数
    static class ConfigValueDTO {
        private String configKey;
        private String configValue;

        // Getters and Setters
        public String getConfigKey() {
            return configKey;
        }

        public void setConfigKey(String configKey) {
            this.configKey = configKey;
        }

        public String getConfigValue() {
            return configValue;
        }

        public void setConfigValue(String configValue) {
            this.configValue = configValue;
        }
    }
}