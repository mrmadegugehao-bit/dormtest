package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 寮信息 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DormVO {

    /** 寮 ID */
    private String id;

    /** 寮名称 */
    private String name;

    /** 地址 */
    private String address;

    /** 性别类型 */
    private String genderType;

    /** 寮种别 */
    private String dormType;

    /** 房间数量 */
    private Integer roomCount;

    /** 定员 */
    private Integer capacity;

    /** 已入住人数 */
    private Integer occupiedCount;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
