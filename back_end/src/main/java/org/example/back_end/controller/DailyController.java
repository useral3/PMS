package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.back_end.entity.DailyReport;
import org.example.back_end.service.DailyService;
import org.example.back_end.common.Result;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.util.Map;

@RestController
@RequestMapping("/daily-reports")
public class DailyController {

    @Autowired
    private DailyService dailyService;

    @PostMapping
    public Result<String> addDaily(@RequestBody DailyReport dailyReport) {
        try {
            boolean success = dailyService.addDaily(dailyReport);
            if (success) {
                return Result.success("日报添加成功");
            }
            return Result.error("日报添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<String> updateDaily(@PathVariable Long id, @RequestBody DailyReport dailyReport) {
        dailyReport.setId(id);
        try {
            boolean success = dailyService.updateDaily(dailyReport);
            if (success) {
                return Result.success("日报更新成功");
            }
            return Result.error("日报更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteDaily(@PathVariable Long id) {
        try {
            boolean success = dailyService.deleteDaily(id);
            if (success) {
                return Result.success("日报删除成功");
            }
            return Result.error("日报删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/submit")
    public Result<String> submitDaily(@PathVariable Long id) {
        try {
            boolean success = dailyService.submitDaily(id);
            if (success) {
                return Result.success("日报提交成功");
            }
            return Result.error("日报提交失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-list")
    public PageResponse<DailyReport> getMyDailyList(
            @RequestParam Long userId,
            PageRequest pageRequest) {
        return dailyService.getMyDailyList(userId, pageRequest);
    }

    @GetMapping("/dept-list")
    public PageResponse<DailyReport> getDeptDailyList(
            @RequestParam String deptName,
            PageRequest pageRequest) {
        return dailyService.getDeptDailyList(deptName, pageRequest);
    }

    @PutMapping("/{id}/attachment")
    public Result<String> uploadAttachment(@PathVariable Long id, @RequestBody Map<String, String> attachmentInfo) {
        String attachmentUrl = attachmentInfo.get("attachmentUrl");
        boolean success = dailyService.uploadAttachment(id, attachmentUrl);
        if (success) {
            return Result.success("附件上传成功");
        }
        return Result.error("附件上传失败");
    }
}