package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.back_end.entity.OperationLog;
import org.example.back_end.service.LogService;
import org.example.back_end.common.Result;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

@RestController
@RequestMapping("/logs")
public class LogController {

    @Autowired
    private LogService logService;

    @GetMapping
    public PageResponse<OperationLog> getLogList(PageRequest pageRequest) {
        return logService.getLogList(pageRequest);
    }
}