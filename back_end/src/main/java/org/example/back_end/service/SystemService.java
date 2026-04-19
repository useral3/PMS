package org.example.back_end.service;

import org.example.back_end.entity.SystemConfig;

import java.util.List;

public interface SystemService {
    // 系统备份功能
    boolean backupDatabase();

    // 获取系统配置
    SystemConfig getConfigByKey(String configKey);

    // 获取所有系统配置
    List<SystemConfig> getAllConfigs();

    // 更新系统配置
    boolean updateConfig(SystemConfig config);

    // 创建或更新系统配置
    boolean saveOrUpdateConfig(String configKey, String configValue, String configDesc);
}