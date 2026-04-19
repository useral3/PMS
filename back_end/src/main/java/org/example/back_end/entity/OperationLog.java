package org.example.back_end.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long operateUserId; // 操作人ID
    
    private String operateContent; // 操作内容
    
    private String operateIp; // 操作IP
    
    private String operateResult; // 操作结果 success-成功 failure-失败
    
    private LocalDateTime operateTime; // 操作时间
}