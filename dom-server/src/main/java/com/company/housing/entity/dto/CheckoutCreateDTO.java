package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退寮申请创建 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutCreateDTO {

    /** 退寮人姓名 */
    @NotBlank(message = "退寮者名は必須です")
    private String residentName;

    /** 当前房间 ID */
    @NotBlank(message = "部屋IDは必須です")
    private String roomId;

    /** 当前寮 ID */
    @NotBlank(message = "寮IDは必須です")
    private String dormId;

    /** 计划退寮日期（yyyy-MM-dd） */
    @NotBlank(message = "退寮予定日は必須です")
    private String plannedDate;

    /** 退寮理由 */
    @NotBlank(message = "退寮理由は必須です")
    private String reason;

    /** 备注 */
    private String remarks;
}
