package org.example.back_end.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.back_end.dto.DailyStatDTO;
import org.example.back_end.dto.DeptStatDTO;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatisticsMapper {
    
    /**
     * 个人日报统计
     */
    DailyStatDTO getDailyStatByUser(@Param("userId") Long userId, 
                                   @Param("startDate") LocalDate startDate, 
                                   @Param("endDate") LocalDate endDate);
    
    /**
     * 部门日报统计
     */
    List<DeptStatDTO> getDailyStatByDept(@Param("deptName") String deptName,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);
    
    /**
     * 全公司日报统计
     */
    List<DeptStatDTO> getCompanyDailyStat(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);
}