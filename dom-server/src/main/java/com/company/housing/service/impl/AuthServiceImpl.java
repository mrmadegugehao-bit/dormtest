package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.User;
import com.company.housing.entity.dto.LoginDTO;
import com.company.housing.entity.vo.LoginVO;
import com.company.housing.entity.vo.UserInfoVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.UserMapper;
import com.company.housing.service.AuthService;
import com.company.housing.util.JwtUtil;
import com.company.housing.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    /** Redis 中登录 Token 的 Key 前缀 */
    private static final String REDIS_LOGIN_KEY = Constants.REDIS_PREFIX + "auth:token:";

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;

    public AuthServiceImpl(UserMapper userMapper, JwtUtil jwtUtil, RedisUtil redisUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.redisUtil = redisUtil;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            log.warn("登录失败：用户不存在, username={}", loginDTO.getUsername());
            throw new BusinessException(401, "ユーザー名またはパスワードが正しくありません");
        }

        // 2. 校验密码（当前为简单字符串比较，生产环境应使用 BCrypt 等加密方式）
        if (!loginDTO.getPassword().equals(user.getPassword())) {
            log.warn("登录失败：密码错误, username={}", loginDTO.getUsername());
            throw new BusinessException(401, "ユーザー名またはパスワードが正しくありません");
        }

        // 3. 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 4. 将 Token 缓存到 Redis（7天过期）
        redisUtil.set(REDIS_LOGIN_KEY + user.getId(), token, 7, TimeUnit.DAYS);

        // 5. 构建用户信息 VO
        UserInfoVO userInfoVO = new UserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getRole(),
                user.getAvatar()
        );

        log.info("登录成功：userId={}, username={}", user.getId(), user.getUsername());
        return new LoginVO(token, userInfoVO);
    }

    @Override
    public void logout(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }

        try {
            // 从 Token 中解析用户 ID，清除 Redis 缓存
            String userId = jwtUtil.getUserIdFromToken(token);
            redisUtil.delete(REDIS_LOGIN_KEY + userId);
            log.info("登出成功：userId={}", userId);
        } catch (Exception e) {
            log.warn("登出时 Token 解析失败，跳过缓存清理: {}", e.getMessage());
        }
    }

    @Override
    public UserInfoVO getCurrentUser(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "認証トークンがありません");
        }

        // 从 Token 中解析用户 ID
        String userId;
        try {
            userId = jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("Token 解析失败: {}", e.getMessage());
            throw new BusinessException(401, "認証トークンが無効です");
        }

        // 从数据库查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "ユーザーが見つかりません");
        }

        return new UserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getRole(),
                user.getAvatar()
        );
    }
}
