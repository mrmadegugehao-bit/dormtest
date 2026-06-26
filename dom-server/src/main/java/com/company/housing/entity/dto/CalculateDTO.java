package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮费计算 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculateDTO {

    /** 计算月份（yyyy-MM） */
    @NotBlank(message = "計算月は必須です")
    private String yearMonth;

    /** 寮 ID（可选，不传则计算全部） */
    private String dormId;
}
