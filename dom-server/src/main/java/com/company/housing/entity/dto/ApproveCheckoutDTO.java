package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退寮审批通过 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveCheckoutDTO {

    /** 审批意见（必填） */
    @NotBlank(message = "審査コメントは必須です")
    private String reviewComment;
}
