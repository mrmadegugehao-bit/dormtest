package com.company.housing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 退寮申请实体 — 退寮申请表
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutApplication {

    /** 申请唯一标识 */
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

    /** 计划退寮日期（yyyy-MM-dd） */
    private String plannedDate;

    /** 退寮理由 */
    private String reason;

    /** 备注 */
    private String remarks;

    /** 申请状态：PENDING / APPROVED / COMPLETED / REJECTED */
    private String status;

    /** 审批意见 */
    private String reviewComment;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
