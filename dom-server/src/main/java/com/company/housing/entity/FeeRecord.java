package com.company.housing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 寮费记录实体 — 寮费记录表
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeRecord {

    /** 记录唯一标识 */
    private String id;

    /** 入住人姓名 */
    private String residentName;

    /** 寮名称 */
    private String dormName;

    /** 房间名称 */
    private String roomName;

    /** 费用月份（yyyy-MM） */
    private String feeMonth;

    /** 费用金额（日元） */
    private Integer amount;

    /** 支付状态：UNPAID / PAID / PENDING */
    private String paymentStatus;

    /** 计费规则说明 */
    private String billingRule;

    /** 费用生成时间（yyyy-MM-dd HH:mm:ss） */
    private String generatedAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
