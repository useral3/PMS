package org.example.back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.back_end.entity.OperationLog;
import org.example.back_end.mapper.OperationLogMapper;
import org.example.back_end.service.LogService;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

@Service
@Transactional
public class LogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements LogService {

    @Autowired
    private OperationLogMapper logMapper;

    @Override
    public PageResponse<OperationLog> getLogList(PageRequest pageRequest) {
        Page<OperationLog> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        
        QueryWrapper<OperationLog> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("operate_time");
        
        if (pageRequest.getSortBy() != null && !pageRequest.getSortBy().isEmpty()) {
            if ("asc".equalsIgnoreCase(pageRequest.getSortOrder())) {
                wrapper.orderByAsc(pageRequest.getSortBy());
            } else {
                wrapper.orderByDesc(pageRequest.getSortBy());
            }
        }
        
        Page<OperationLog> logPage = logMapper.selectPage(page, wrapper);
        return PageResponse.of(logPage.getTotal(), logPage.getRecords(), 
                              (int) logPage.getCurrent(), (int) logPage.getSize());
    }

    @Override
    public boolean addLog(OperationLog operationLog) {
        return logMapper.insert(operationLog) > 0;
    }
}