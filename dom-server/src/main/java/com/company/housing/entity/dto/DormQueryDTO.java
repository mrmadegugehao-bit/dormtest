package com.company.housing.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮分页查询 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DormQueryDTO {

    /** 关键字（名称/地址/备注模糊搜索） */
    private String keyword;

    /** 性别类型精确筛选 */
    private String genderType;

    /** 所在地（地址模糊匹配） */
    private String location;

    /** 页码（默认1） */
    private Integer page;

    /** 每页数量（默认10） */
    private Integer pageSize;
}
