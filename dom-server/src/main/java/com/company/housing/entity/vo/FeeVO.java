package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮费记录 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeVO {

    /** 记录 ID */
    private String id;

    /** 入住人姓名 */
    private String residentName;

    /** 寮名称 */
    private String dormName;

    /** 房间名称 */
    private String roomName;

    /** 费用月份 */
    private String feeMonth;

    /** 费用金额（日元） */
    private Integer amount;

    /** 支付状态 */
    private String paymentStatus;

    /** 计费规则说明 */
    private String billingRule;

    /** 费用生成时间 */
    private String generatedAt;

    /** 更新时间 */
    private String updatedAt;
}
