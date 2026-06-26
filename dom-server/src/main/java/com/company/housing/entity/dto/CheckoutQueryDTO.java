package com.company.housing.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退寮申请查询 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutQueryDTO {

    /** 关键字（退寮人姓名模糊搜索） */
    private String keyword;

    /** 申请状态筛选 */
    private String status;

    /** 开始日期（yyyy-MM-dd） */
    private String startDate;

    /** 结束日期（yyyy-MM-dd） */
    private String endDate;

    /** 页码（默认1） */
    private Integer page;

    /** 每页数量（默认10） */
    private Integer pageSize;
}
