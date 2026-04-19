package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.back_end.entity.SystemConfig;
import org.example.back_end.service.SystemService;
import org.example.back_end.common.Result;

import java.util.List;

@RestController
@RequestMapping("/system")
public class SystemController {

    @Autowired
    private SystemService systemService;

    @PostMapping("/backup")
    public Result<String> backupDatabase() {
        try {
            boolean success = systemService.backupDatabase();
            if (success) {
                return Result.success("系统备份成功");
            }
            return Result.error("系统备份失败");
        } catch (Exception e) {
            return Result.error("系统备份失败：" + e.getMessage());
        }
    }

    @GetMapping("/settings")
    public Result<List<SystemConfig>> getSettings() {
        try {
            List<SystemConfig> configs = systemService.getAllConfigs();
            return Result.success(configs);
        } catch (Exception e) {
            return Result.error("获取系统设置失败：" + e.getMessage());
        }
    }

    @PutMapping("/settings")
    public Result<String> updateSettings(@RequestBody SystemConfig config) {
        try {
            boolean success = systemService.updateConfig(config);
            if (success) {
                return Result.success("系统设置更新成功");
            }
            return Result.error("系统设置更新失败");
        } catch (Exception e) {
            return Result.error("系统设置更新失败：" + e.getMessage());
        }
    }
}