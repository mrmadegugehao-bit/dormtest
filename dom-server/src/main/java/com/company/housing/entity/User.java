package com.company.housing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体 — 系统用户表
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /** 用户唯一标识 */
    private String id;

    /** 用户名（登录账号） */
    private String username;

    /** 加密后的密码 */
    private String password;

    /** 显示名称 */
    private String name;

    /** 角色：ADMIN / MANAGER / FINANCE / USER */
    private String role;

    /** 头像 URL */
    private String avatar;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
