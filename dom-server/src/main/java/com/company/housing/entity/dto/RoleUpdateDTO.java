package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 角色权限更新 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleUpdateDTO {

    /** 权限列表 */
    @NotEmpty(message = "権限リストは必須です")
    private List<String> permissions;
}
