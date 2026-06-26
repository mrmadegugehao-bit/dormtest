package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入寮审批通过 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveDTO {

    /** 分配的房间 ID */
    @NotBlank(message = "割り当て部屋は必須です")
    private String assignedRoomId;

    /** 审批意见 */
    private String reviewComment;
}
