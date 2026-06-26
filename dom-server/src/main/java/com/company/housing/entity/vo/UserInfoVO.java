package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户简要信息 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVO {

    /** 用户 ID */
    private String id;

    /** 用户名 */
    private String username;

    /** 显示名称 */
    private String name;

    /** 角色 */
    private String role;

    /** 头像 URL */
    private String avatar;
}
