package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮费查询 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeQueryDTO {

    /** 关键字（入住人姓名模糊搜索） */
    private String keyword;

    /** 费用月份（yyyy-MM） */
    private String feeMonth;

    /** 寮 ID 筛选 */
    private String dormId;

    /** 支付状态筛选 */
    private String paymentStatus;

    /** 页码（默认1） */
    private Integer page;

    /** 每页数量（默认10） */
    private Integer pageSize;
}
