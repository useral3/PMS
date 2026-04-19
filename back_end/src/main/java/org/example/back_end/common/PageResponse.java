package org.example.back_end.common;

import lombok.Data;

import java.util.List;

@Data
public class PageResponse<T> {
    private Long total;
    private List<T> records;
    private Integer pageNum;
    private Integer pageSize;
    private Integer totalPages;

    public static <T> PageResponse<T> of(Long total, List<T> records, Integer pageNum, Integer pageSize) {
        PageResponse<T> response = new PageResponse<>();
        response.total = total;
        response.records = records;
        response.pageNum = pageNum;
        response.pageSize = pageSize;
        response.totalPages = (int) Math.ceil((double) total / pageSize);
        return response;
    }
}