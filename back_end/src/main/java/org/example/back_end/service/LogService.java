package org.example.back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.back_end.entity.OperationLog;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

public interface LogService extends IService<OperationLog> {
    PageResponse<OperationLog> getLogList(PageRequest pageRequest);
    
    boolean addLog(OperationLog operationLog);
}