package org.example.back_end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.back_end.entity.DailyReport;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DailyReportMapper extends BaseMapper<DailyReport> {
    /**
     * 根据用户ID和日期范围查询日报
     */
    List<DailyReport> getDailyReportsByUserAndDate(@Param("userId") Long userId, 
                                                  @Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);

    /**
     * 根据部门名称和日期范围查询日报
     */
    List<DailyReport> getDailyReportsByDeptAndDate(@Param("deptName") String deptName, 
                                                  @Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);

    /**
     * 根据日期范围查询全公司日报
     */
    List<DailyReport> getDailyReportsByCompanyAndDate(@Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate);
}