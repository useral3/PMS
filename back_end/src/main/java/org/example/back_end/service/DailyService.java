package org.example.back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.back_end.entity.DailyReport;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.time.LocalDate;
import java.util.List;

public interface DailyService extends IService<DailyReport> {
    boolean addDaily(DailyReport dailyReport);
    
    boolean updateDaily(DailyReport dailyReport);
    
    boolean deleteDaily(Long id);
    
    boolean submitDaily(Long id);
    
    PageResponse<DailyReport> getMyDailyList(Long userId, PageRequest pageRequest);
    
    PageResponse<DailyReport> getDeptDailyList(String deptName, PageRequest pageRequest);
    
    boolean uploadAttachment(Long dailyId, String attachmentUrl);
    
    List<DailyReport> getDailyListByDateAndUser(LocalDate date, Long userId);
}