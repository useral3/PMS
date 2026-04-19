package org.example.back_end.service.impl;

import org.example.back_end.entity.SystemConfig;
import org.example.back_end.mapper.SystemConfigMapper;
import org.example.back_end.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class SystemServiceImpl implements SystemService {

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Override
    public boolean backupDatabase() {
        try {
            // 获取当前时间作为备份文件名的一部分
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss"));
            
            // 解析数据库连接URL获取数据库名
            String dbName = parseDatabaseName(dbUrl);
            
            // 备份目录
            String backupDir = "backup";
            File dir = new File(backupDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 备份文件名
            String backupFile = backupDir + "/db_backup_" + timestamp + ".sql";
            
            // 构建mysqldump命令
            ProcessBuilder pb = new ProcessBuilder("mysqldump", "-hlocalhost", "-u" + dbUsername, 
                "-p" + dbPassword, "--routines", "--triggers", dbName);
            pb.redirectOutput(new File(backupFile));
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            return exitCode == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public SystemConfig getConfigByKey(String configKey) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SystemConfig> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("config_key", configKey);
        return systemConfigMapper.selectOne(wrapper);
    }

    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigMapper.selectList(null);
    }

    @Override
    public boolean updateConfig(SystemConfig config) {
        config.setUpdateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return systemConfigMapper.updateById(config) > 0;
    }

    @Override
    public boolean saveOrUpdateConfig(String configKey, String configValue, String configDesc) {
        SystemConfig existingConfig = getConfigByKey(configKey);
        if (existingConfig != null) {
            existingConfig.setConfigValue(configValue);
            existingConfig.setConfigDesc(configDesc);
            existingConfig.setUpdateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            return systemConfigMapper.updateById(existingConfig) > 0;
        } else {
            SystemConfig newConfig = new SystemConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            newConfig.setConfigDesc(configDesc);
            newConfig.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            newConfig.setUpdateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            return systemConfigMapper.insert(newConfig) > 0;
        }
    }

    private String parseDatabaseName(String dbUrl) {
        // 解析URL以获取数据库名，例如 jdbc:mysql://localhost:3306/database_name
        int lastSlashIndex = dbUrl.lastIndexOf("/");
        if (lastSlashIndex != -1) {
            return dbUrl.substring(lastSlashIndex + 1);
        }
        return "";
    }
}