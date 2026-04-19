package org.example.back_end.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_approval")
public class Approval {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long dailyId; // 日报ID
    
    private Long approverId; // 审批人ID
    
    private Integer approvalLevel; // 审批层级
    
    private String approvalResult; // 审批结果 pass-通过 reject-驳回
    
    private String approvalOpinion; // 审批意见
    
    private LocalDateTime approvalTime; // 审批时间
}