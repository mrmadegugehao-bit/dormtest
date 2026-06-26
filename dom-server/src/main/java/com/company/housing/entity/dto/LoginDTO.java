package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录请求 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {

    /** 用户名 */
    @NotBlank(message = "ユーザー名は必須です")
    private String username;

    /** 密码 */
    @NotBlank(message = "パスワードは必須です")
    private String password;
}
