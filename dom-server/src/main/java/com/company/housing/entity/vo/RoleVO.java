package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 角色 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleVO {

    /** 角色 ID */
    private String id;

    /** 角色名称 */
    private String name;

    /** 权限列表 */
    private List<String> permissions;

    /** 角色描述 */
    private String description;
}
