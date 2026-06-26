package com.company.housing.entity.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寮创建/修改请求 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DormCreateDTO {

    /** 寮名称 */
    @NotBlank(message = "寮名称は必須です")
    private String name;

    /** 地址 */
    @NotBlank(message = "住所は必須です")
    private String address;

    /** 性别类型：MALE / FEMALE */
    @NotBlank(message = "性別区分は必須です")
    private String genderType;

    /** 寮种别 */
    @NotBlank(message = "寮種別は必須です")
    private String dormType;

    /** 房间数量（≥1） */
    @NotNull(message = "部屋数は必須です")
    @Min(value = 1, message = "部屋数は1以上である必要があります")
    private Integer roomCount;

    /** 定员（≥1） */
    @NotNull(message = "定員は必須です")
    @Min(value = 1, message = "定員は1以上である必要があります")
    private Integer capacity;

    /** 备注 */
    private String remark;
}
