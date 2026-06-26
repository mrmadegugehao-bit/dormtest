package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 部屋信息 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomVO {

    /** 部屋 ID */
    private String id;

    /** 所属寮 ID */
    private String dormId;

    /** 所属寮名称 */
    private String dormName;

    /** 部屋名称 */
    private String name;

    /** 面积（m²） */
    private Double area;

    /** 定员 */
    private Integer capacity;

    /** 当前入住人数 */
    private Integer occupiedCount;

    /** 房态 */
    private String status;

    /** 房型 */
    private String type;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
