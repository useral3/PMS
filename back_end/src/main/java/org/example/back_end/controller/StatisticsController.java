package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.back_end.service.StatisticsService;
import org.example.back_end.common.Result;
import org.example.back_end.dto.DailyStatDTO;
import org.example.back_end.dto.DeptStatDTO;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/daily-stat")
    public Result<DailyStatDTO> getMyDailyStat(
            @RequestParam Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        DailyStatDTO stat = statisticsService.getMyDailyStat(userId, start, end);
        return Result.success(stat);
    }

    @GetMapping("/dept-stat")
    public Result<List<DeptStatDTO>> getDeptDailyStat(
            @RequestParam String deptName,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        List<DeptStatDTO> stats = statisticsService.getDeptDailyStat(deptName, start, end);
        return Result.success(stats);
    }

    @GetMapping("/company-stat")
    public Result<List<DeptStatDTO>> getCompanyDailyStat(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        List<DeptStatDTO> stats = statisticsService.getCompanyDailyStat(start, end);
        return Result.success(stats);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportDailyData(
            @RequestParam(required = false) String statisticsType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Long userId) {
        try {
            // 根据不同的统计类型导出数据
            byte[] excelData = statisticsService.exportDailyData(statisticsType, startDate, endDate, deptName, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "daily_report_statistics.xlsx");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
        } catch (Exception e) {
            e.printStackTrace();
            // 返回错误响应
            return ResponseEntity.internalServerError().build();
        }
    }
}