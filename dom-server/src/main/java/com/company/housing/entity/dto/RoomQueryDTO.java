package com.company.housing.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部屋分页查询 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomQueryDTO {

    /** 关键字（部屋名/寮名/备注模糊搜索） */
    private String keyword;

    /** 所属寮 ID */
    private String dormId;

    /** 定员筛选 */
    private Integer capacity;

    /** 房态筛选：EMPTY / IN_USE / RESERVED */
    private String status;

    /** 页码（默认1） */
    private Integer page;

    /** 每页数量（默认10） */
    private Integer pageSize;
}
