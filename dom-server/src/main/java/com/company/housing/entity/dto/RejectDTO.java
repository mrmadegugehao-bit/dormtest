package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入寮审批拒绝 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RejectDTO {

    /** 审批拒绝理由 */
    @NotBlank(message = "却下理由は必須です")
    private String reviewComment;
}
