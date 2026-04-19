package org.example.back_end.service;

import org.example.back_end.dto.DailyStatDTO;
import org.example.back_end.dto.DeptStatDTO;

import java.time.LocalDate;
import java.util.List;

public interface StatisticsService {
    DailyStatDTO getMyDailyStat(Long userId, LocalDate startDate, LocalDate endDate);

    List<DeptStatDTO> getDeptDailyStat(String deptName, LocalDate startDate, LocalDate endDate);

    List<DeptStatDTO> getCompanyDailyStat(LocalDate startDate, LocalDate endDate);

    byte[] exportDailyData(String statisticsType, String startDate, String endDate, String deptName, Long userId);
}