package com.company.housing.entity.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部屋创建/修改请求 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomCreateDTO {

    /** 所属寮 ID */
    @NotBlank(message = "所属寮IDは必須です")
    private String dormId;

    /** 部屋名称 */
    @NotBlank(message = "部屋名称は必須です")
    private String name;

    /** 面积（m²，≥10） */
    @NotNull(message = "面積は必須です")
    private Double area;

    /** 定员（1~3） */
    @NotNull(message = "定員は必須です")
    @Min(value = 1, message = "定員は1以上である必要があります")
    private Integer capacity;

    /** 房型 */
    private String type;

    /** 备注 */
    private String remark;
}
