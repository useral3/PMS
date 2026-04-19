package org.example.back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.back_end.entity.Approval;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.util.List;

public interface ApprovalService extends IService<Approval> {
    PageResponse<Approval> getPendingApprovalList(Long approverId, PageRequest pageRequest);
    
    PageResponse<Approval> getHandledApprovalList(Long approverId, PageRequest pageRequest);
    
    boolean handleApproval(Long approvalId, String result, String opinion);
    
    List<Approval> getApprovalRecordByDailyId(Long dailyId);
    
    boolean createApproval(Long dailyId, Long approverId, Integer level);
}