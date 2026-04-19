package org.example.back_end.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_daily_report")
public class DailyReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId; // 用户ID
    
    private LocalDate dailyDate; // 日报日期
    
    private String workContent; // 工作内容
    
    private Double workHour; // 工作时长
    
    private String workAchievement; // 工作成果
    
    private String attachmentUrl; // 附件路径
    
    private String dailyStatus; // 日报状态 draft-草稿 pending-待审批 approved-已通过 rejected-已驳回
    
    private LocalDateTime submitTime; // 提交时间
    
    private LocalDateTime createTime; // 创建时间
    
    private LocalDateTime updateTime; // 更新时间
}