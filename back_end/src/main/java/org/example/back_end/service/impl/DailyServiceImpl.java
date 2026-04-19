package org.example.back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.back_end.entity.DailyReport;
import org.example.back_end.mapper.DailyReportMapper;
import org.example.back_end.service.DailyService;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DailyServiceImpl extends ServiceImpl<DailyReportMapper, DailyReport> implements DailyService {

    @Autowired
    private DailyReportMapper dailyReportMapper;

    @Override
    public boolean addDaily(DailyReport dailyReport) {
        // 检查同一天是否已经存在日报
        QueryWrapper<DailyReport> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", dailyReport.getUserId())
               .eq("daily_date", dailyReport.getDailyDate());
        long count = dailyReportMapper.selectCount(wrapper);
        
        if (count > 0) {
            throw new RuntimeException("该日期已存在日报，请勿重复提交");
        }
        
        dailyReport.setDailyStatus("draft"); // 默认为草稿状态
        dailyReport.setCreateTime(LocalDateTime.now());
        dailyReport.setUpdateTime(LocalDateTime.now());
        return dailyReportMapper.insert(dailyReport) > 0;
    }

    @Override
    public boolean updateDaily(DailyReport dailyReport) {
        // 检查日报状态，已审批的不能修改
        DailyReport existing = dailyReportMapper.selectById(dailyReport.getId());
        if (existing == null) {
            throw new RuntimeException("日报不存在");
        }
        
        if ("approved".equals(existing.getDailyStatus())) {
            throw new RuntimeException("已审批的日报不能修改");
        }
        
        dailyReport.setUpdateTime(LocalDateTime.now());
        return dailyReportMapper.updateById(dailyReport) > 0;
    }

    @Override
    public boolean deleteDaily(Long id) {
        DailyReport dailyReport = dailyReportMapper.selectById(id);
        if (dailyReport == null) {
            throw new RuntimeException("日报不存在");
        }
        
        if (!"draft".equals(dailyReport.getDailyStatus())) {
            throw new RuntimeException("只能删除草稿状态的日报");
        }
        
        return dailyReportMapper.deleteById(id) > 0;
    }

    @Override
    public boolean submitDaily(Long id) {
        DailyReport dailyReport = dailyReportMapper.selectById(id);
        if (dailyReport == null) {
            throw new RuntimeException("日报不存在");
        }
        
        if (!"draft".equals(dailyReport.getDailyStatus()) && !"rejected".equals(dailyReport.getDailyStatus())) {
            throw new RuntimeException("只有草稿或被驳回的日报才能提交");
        }
        
        dailyReport.setDailyStatus("pending"); // 设置为待审批
        dailyReport.setSubmitTime(LocalDateTime.now());
        dailyReport.setUpdateTime(LocalDateTime.now());
        return dailyReportMapper.updateById(dailyReport) > 0;
    }

    @Override
    public PageResponse<DailyReport> getMyDailyList(Long userId, PageRequest pageRequest) {
        Page<DailyReport> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        
        QueryWrapper<DailyReport> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("create_time");
        
        if (pageRequest.getSortBy() != null && !pageRequest.getSortBy().isEmpty()) {
            if ("asc".equalsIgnoreCase(pageRequest.getSortOrder())) {
                wrapper.orderByAsc(pageRequest.getSortBy());
            } else {
                wrapper.orderByDesc(pageRequest.getSortBy());
            }
        }
        
        Page<DailyReport> dailyPage = dailyReportMapper.selectPage(page, wrapper);
        return PageResponse.of(dailyPage.getTotal(), dailyPage.getRecords(), 
                              (int) dailyPage.getCurrent(), (int) dailyPage.getSize());
    }

    @Override
    public PageResponse<DailyReport> getDeptDailyList(String deptName, PageRequest pageRequest) {
        Page<DailyReport> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        
        QueryWrapper<DailyReport> wrapper = new QueryWrapper<>();
        wrapper.inSql("user_id", "SELECT id FROM t_user WHERE dept_name = '" + deptName + "'")
               .orderByDesc("create_time");
        
        if (pageRequest.getSortBy() != null && !pageRequest.getSortBy().isEmpty()) {
            if ("asc".equalsIgnoreCase(pageRequest.getSortOrder())) {
                wrapper.orderByAsc(pageRequest.getSortBy());
            } else {
                wrapper.orderByDesc(pageRequest.getSortBy());
            }
        }
        
        Page<DailyReport> dailyPage = dailyReportMapper.selectPage(page, wrapper);
        return PageResponse.of(dailyPage.getTotal(), dailyPage.getRecords(), 
                              (int) dailyPage.getCurrent(), (int) dailyPage.getSize());
    }

    @Override
    public boolean uploadAttachment(Long dailyId, String attachmentUrl) {
        DailyReport dailyReport = dailyReportMapper.selectById(dailyId);
        if (dailyReport == null) {
            throw new RuntimeException("日报不存在");
        }
        
        if (!"draft".equals(dailyReport.getDailyStatus()) && !"rejected".equals(dailyReport.getDailyStatus())) {
            throw new RuntimeException("只能为草稿或被驳回的日报上传附件");
        }
        
        dailyReport.setAttachmentUrl(attachmentUrl);
        dailyReport.setUpdateTime(LocalDateTime.now());
        return dailyReportMapper.updateById(dailyReport) > 0;
    }

    @Override
    public List<DailyReport> getDailyListByDateAndUser(LocalDate date, Long userId) {
        QueryWrapper<DailyReport> wrapper = new QueryWrapper<>();
        wrapper.eq("daily_date", date)
               .eq("user_id", userId);
        return dailyReportMapper.selectList(wrapper);
    }
}