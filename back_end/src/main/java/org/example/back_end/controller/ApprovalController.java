package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.back_end.entity.Approval;
import org.example.back_end.service.ApprovalService;
import org.example.back_end.common.Result;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/approvals")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    @GetMapping("/pending")
    public PageResponse<Approval> getPendingApprovalList(
            @RequestParam Long approverId,
            PageRequest pageRequest) {
        return approvalService.getPendingApprovalList(approverId, pageRequest);
    }

    @GetMapping("/handled")
    public PageResponse<Approval> getHandledApprovalList(
            @RequestParam Long approverId,
            PageRequest pageRequest) {
        return approvalService.getHandledApprovalList(approverId, pageRequest);
    }

    @PutMapping("/{id}/handle")
    public Result<String> handleApproval(@PathVariable Long id, @RequestBody Map<String, String> approvalInfo) {
        String result = approvalInfo.get("result");
        String opinion = approvalInfo.get("opinion");
        boolean success = approvalService.handleApproval(id, result, opinion);
        if (success) {
            return Result.success("审批处理成功");
        }
        return Result.error("审批处理失败");
    }

    @GetMapping("/record/{dailyId}")
    public Result<List<Approval>> getApprovalRecordByDailyId(@PathVariable Long dailyId) {
        List<Approval> approvals = approvalService.getApprovalRecordByDailyId(dailyId);
        return Result.success(approvals);
    }
}