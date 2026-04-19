package org.example.back_end.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.example.back_end.dto.DailyStatDTO;
import org.example.back_end.dto.DeptStatDTO;
import org.example.back_end.entity.DailyReport;
import org.example.back_end.entity.User;
import org.example.back_end.mapper.DailyReportMapper;
import org.example.back_end.mapper.StatisticsMapper;
import org.example.back_end.mapper.UserMapper;
import org.example.back_end.service.StatisticsService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;
    
    @Autowired
    private DailyReportMapper dailyReportMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public DailyStatDTO getMyDailyStat(Long userId, LocalDate startDate, LocalDate endDate) {
        return statisticsMapper.getDailyStatByUser(userId, startDate, endDate);
    }

    @Override
    public List<DeptStatDTO> getDeptDailyStat(String deptName, LocalDate startDate, LocalDate endDate) {
        return statisticsMapper.getDailyStatByDept(deptName, startDate, endDate);
    }

    @Override
    public List<DeptStatDTO> getCompanyDailyStat(LocalDate startDate, LocalDate endDate) {
        return statisticsMapper.getCompanyDailyStat(startDate, endDate);
    }

    @Override
    public byte[] exportDailyData(String statisticsType, String startDate, String endDate, String deptName, Long userId) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("日报统计");

            // 创建标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 创建数据行样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setWrapText(true); // 自动换行

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "姓名", "部门", "日期", "工作内容", "状态", "提交时间"};

            // 设置表头
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 根据统计类型查询数据
            List<DailyReport> dailyReports = new ArrayList<>();
            
            if ("personal".equals(statisticsType)) {
                // 获取个人日报数据
                dailyReports = getPersonalDailyReports(userId, LocalDate.parse(startDate), LocalDate.parse(endDate));
            } else if ("department".equals(statisticsType)) {
                // 获取部门日报数据
                dailyReports = getDepartmentDailyReports(deptName, LocalDate.parse(startDate), LocalDate.parse(endDate));
            } else {
                // 获取公司日报数据
                dailyReports = getCompanyDailyReports(LocalDate.parse(startDate), LocalDate.parse(endDate));
            }

            // 填充数据行
            int rowNum = 1;
            for (DailyReport report : dailyReports) {
                Row row = sheet.createRow(rowNum++);
                
                User user = userMapper.selectById(report.getUserId());
                
                row.createCell(0).setCellValue(report.getId() != null ? report.getId().toString() : "");
                row.createCell(1).setCellValue(user != null ? user.getUserName() : "");
                row.createCell(2).setCellValue(user != null ? user.getDeptName() : "");
                row.createCell(3).setCellValue(report.getDailyDate() != null ? report.getDailyDate().toString() : "");
                row.createCell(4).setCellValue(report.getWorkContent() != null ? report.getWorkContent() : "");
                row.createCell(5).setCellValue(report.getDailyStatus() != null ? report.getDailyStatus() : "");
                row.createCell(6).setCellValue(report.getSubmitTime() != null ? report.getSubmitTime().toString() : "");
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0]; // 返回空字节数组表示失败
        }
    }

    // 辅助方法：获取个人日报数据
    private List<DailyReport> getPersonalDailyReports(Long userId, LocalDate startDate, LocalDate endDate) {
        // 查询特定用户在指定日期范围内的日报
        return dailyReportMapper.getDailyReportsByUserAndDate(userId, startDate, endDate);
    }

    // 辅助方法：获取部门日报数据
    private List<DailyReport> getDepartmentDailyReports(String deptName, LocalDate startDate, LocalDate endDate) {
        // 查询特定部门在指定日期范围内的日报
        return dailyReportMapper.getDailyReportsByDeptAndDate(deptName, startDate, endDate);
    }

    // 辅助方法：获取公司日报数据
    private List<DailyReport> getCompanyDailyReports(LocalDate startDate, LocalDate endDate) {
        // 查询全公司在指定日期范围内的日报
        return dailyReportMapper.getDailyReportsByCompanyAndDate(startDate, endDate);
    }
}