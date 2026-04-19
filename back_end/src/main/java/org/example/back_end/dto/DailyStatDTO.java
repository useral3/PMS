package org.example.back_end.dto;

import lombok.Data;

@Data
public class DailyStatDTO {
    private Long userId;
    private String userName;
    private String deptName;
    private Integer totalDays; // 总填报天数
    private Double totalHours; // 总时长
    private Integer approvedCount; // 通过数量
    private Integer rejectedCount; // 驳回数量
}