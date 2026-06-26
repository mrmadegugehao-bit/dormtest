package com.company.housing.service;

import com.company.housing.entity.dto.LoginDTO;
import com.company.housing.entity.vo.LoginVO;
import com.company.housing.entity.vo.UserInfoVO;

/**
 * 认证服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface AuthService {

    /**
     * 用户登录
     * <p>
     * 验证用户名密码，生成 JWT Token，返回登录信息。
     *
     * @param loginDTO 登录请求参数
     * @return 登录响应（token + 用户信息）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户登出
     * <p>
     * 清除 Redis 中的登录缓存。
     *
     * @param token JWT 令牌
     */
    void logout(String token);

    /**
     * 获取当前用户信息
     *
     * @param token JWT 令牌
     * @return 用户信息
     */
    UserInfoVO getCurrentUser(String token);
}
