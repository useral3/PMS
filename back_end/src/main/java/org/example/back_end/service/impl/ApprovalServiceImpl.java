package org.example.back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.back_end.entity.Approval;
import org.example.back_end.entity.DailyReport;
import org.example.back_end.mapper.ApprovalMapper;
import org.example.back_end.mapper.DailyReportMapper;
import org.example.back_end.service.ApprovalService;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ApprovalServiceImpl extends ServiceImpl<ApprovalMapper, Approval> implements ApprovalService {

    @Autowired
    private ApprovalMapper approvalMapper;
    
    @Autowired
    private DailyReportMapper dailyReportMapper;

    @Override
    public PageResponse<Approval> getPendingApprovalList(Long approverId, PageRequest pageRequest) {
        Page<Approval> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        
        // 查询待审批的任务，即审批结果为空或状态为待审批的日报
        QueryWrapper<Approval> wrapper = new QueryWrapper<>();
        wrapper.eq("approver_id", approverId)
               .isNull("approval_result") // 尚未审批
               .orderByDesc("approval_time");
        
        if (pageRequest.getSortBy() != null && !pageRequest.getSortBy().isEmpty()) {
            if ("asc".equalsIgnoreCase(pageRequest.getSortOrder())) {
                wrapper.orderByAsc(pageRequest.getSortBy());
            } else {
                wrapper.orderByDesc(pageRequest.getSortBy());
            }
        }
        
        Page<Approval> approvalPage = approvalMapper.selectPage(page, wrapper);
        return PageResponse.of(approvalPage.getTotal(), approvalPage.getRecords(), 
                              (int) approvalPage.getCurrent(), (int) approvalPage.getSize());
    }

    @Override
    public PageResponse<Approval> getHandledApprovalList(Long approverId, PageRequest pageRequest) {
        Page<Approval> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        
        QueryWrapper<Approval> wrapper = new QueryWrapper<>();
        wrapper.eq("approver_id", approverId)
               .isNotNull("approval_result") // 已审批
               .orderByDesc("approval_time");
        
        if (pageRequest.getSortBy() != null && !pageRequest.getSortBy().isEmpty()) {
            if ("asc".equalsIgnoreCase(pageRequest.getSortOrder())) {
                wrapper.orderByAsc(pageRequest.getSortBy());
            } else {
                wrapper.orderByDesc(pageRequest.getSortBy());
            }
        }
        
        Page<Approval> approvalPage = approvalMapper.selectPage(page, wrapper);
        return PageResponse.of(approvalPage.getTotal(), approvalPage.getRecords(), 
                              (int) approvalPage.getCurrent(), (int) approvalPage.getSize());
    }

    @Override
    public boolean handleApproval(Long approvalId, String result, String opinion) {
        Approval approval = approvalMapper.selectById(approvalId);
        if (approval == null) {
            throw new RuntimeException("审批记录不存在");
        }
        
        if (approval.getApprovalResult() != null) {
            throw new RuntimeException("该审批已处理，不能重复操作");
        }
        
        // 更新审批记录
        approval.setApprovalResult(result);
        approval.setApprovalOpinion(opinion);
        approval.setApprovalTime(LocalDateTime.now());
        
        boolean updateSuccess = approvalMapper.updateById(approval) > 0;
        if (!updateSuccess) {
            throw new RuntimeException("更新审批记录失败");
        }
        
        // 更新对应的日报状态
        DailyReport dailyReport = dailyReportMapper.selectById(approval.getDailyId());
        if (dailyReport != null) {
            if ("pass".equals(result)) {
                dailyReport.setDailyStatus("approved");
            } else if ("reject".equals(result)) {
                dailyReport.setDailyStatus("rejected");
            }
            dailyReportMapper.updateById(dailyReport);
        }
        
        return true;
    }

    @Override
    public List<Approval> getApprovalRecordByDailyId(Long dailyId) {
        QueryWrapper<Approval> wrapper = new QueryWrapper<>();
        wrapper.eq("daily_id", dailyId)
               .orderByAsc("approval_level");
        return approvalMapper.selectList(wrapper);
    }

    @Override
    public boolean createApproval(Long dailyId, Long approverId, Integer level) {
        Approval approval = new Approval();
        approval.setDailyId(dailyId);
        approval.setApproverId(approverId);
        approval.setApprovalLevel(level);
        approval.setApprovalTime(LocalDateTime.now());
        
        return approvalMapper.insert(approval) > 0;
    }
}