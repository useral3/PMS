package org.example.back_end.dto;

import lombok.Data;

@Data
public class DeptStatDTO {
    private String deptName;
    private Integer userCount; // 部门人数
    private Integer totalDays; // 总填报天数
    private Double totalHours; // 总时长
    private Double passRate; // 通过率
}