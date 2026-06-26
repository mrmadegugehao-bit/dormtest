package com.company.housing.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作日志查询 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogQueryDTO {

    /** 操作人筛选 */
    private String operator;

    /** 操作动作筛选 */
    private String action;

    /** 开始日期（yyyy-MM-dd） */
    private String startDate;

    /** 结束日期（yyyy-MM-dd） */
    private String endDate;

    /** 页码（默认1） */
    private Integer page;

    /** 每页数量（默认10） */
    private Integer pageSize;
}
