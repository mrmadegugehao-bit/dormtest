package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入寮申请 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckinVO {

    /** 申请 ID */
    private String id;

    /** 申请人姓名 */
    private String applicantName;

    /** 申请人类型 */
    private String applicantType;

    /** 性别 */
    private String gender;

    /** 首选寮 ID */
    private String preferredDormId;

    /** 首选寮名称 */
    private String preferredDormName;

    /** 希望入住日期 */
    private String preferredDate;

    /** 申请状态 */
    private String status;

    /** 分配的房间 ID */
    private String assignedRoomId;

    /** 分配的房间名称 */
    private String assignedRoomName;

    /** 备注 */
    private String remarks;

    /** 审批意见 */
    private String reviewComment;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;
}
