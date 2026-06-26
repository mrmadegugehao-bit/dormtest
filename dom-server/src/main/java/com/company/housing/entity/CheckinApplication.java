package com.company.housing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 入寮申请实体 — 入寮申请表
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckinApplication {

    /** 申请唯一标识 */
    private String id;

    /** 申请人姓名 */
    private String applicantName;

    /** 申请人类型：JAPANESE / CHINA_ASSIGNMENT */
    private String applicantType;

    /** 性别：MALE / FEMALE */
    private String gender;

    /** 首选寮 ID */
    private String preferredDormId;

    /** 首选寮名称 */
    private String preferredDormName;

    /** 希望入住日期（yyyy-MM-dd） */
    private String preferredDate;

    /** 申请状态：PENDING / APPROVED / REJECTED */
    private String status;

    /** 分配的房间 ID（审批通过后赋值） */
    private String assignedRoomId;

    /** 分配的房间名称 */
    private String assignedRoomName;

    /** 备注 */
    private String remarks;

    /** 审批意见 */
    private String reviewComment;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
