package com.company.housing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 角色实体 — 角色表
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    /** 角色唯一标识 */
    private String id;

    /** 角色名称：ADMIN / MANAGER / FINANCE / USER */
    private String name;

    /** 权限列表（逗号分隔存储） */
    private String permissions;

    /** 角色描述 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
