package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退寮申请 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutVO {

    /** 申请 ID */
    private String id;

    /** 退寮人姓名 */
    private String residentName;

    /** 当前房间 ID */
    private String roomId;

    /** 当前房间名称 */
    private String roomName;

    /** 当前寮 ID */
    private String dormId;

    /** 当前寮名称 */
    private String dormName;

    /** 计划退寮日期 */
    private String plannedDate;

    /** 退寮理由 */
    private String reason;

    /** 备注 */
    private String remarks;

    /** 申请状态 */
    private String status;

    /** 审批意见 */
    private String reviewComment;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;
}
