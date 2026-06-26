package com.company.housing.controller;

import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.LoginDTO;
import com.company.housing.entity.vo.LoginVO;
import com.company.housing.entity.vo.UserInfoVO;
import com.company.housing.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * <p>
 * 负责用户登录、登出、获取当前用户信息。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户登录
     * <p>
     * POST /api/auth/login
     *
     * @param loginDTO 登录参数 {username, password}
     * @return 登录信息 {token, userInfo}
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("登录请求: username={}", loginDTO.getUsername());
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success("ログイン成功", loginVO);
    }

    /**
     * 用户登出
     * <p>
     * POST /api/auth/logout
     *
     * @param token 请求头中的 Authorization Token
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        log.info("登出请求");
        // 去除 "Bearer " 前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        authService.logout(token);
        return Result.success("ログアウトしました", null);
    }

    /**
     * 获取当前用户信息
     * <p>
     * GET /api/auth/current-user
     *
     * @param token 请求头中的 Authorization Token
     * @return 当前用户信息
     */
    @GetMapping("/current-user")
    public Result<UserInfoVO> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String token) {
        log.info("获取当前用户信息请求");
        // 去除 "Bearer " 前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        UserInfoVO userInfo = authService.getCurrentUser(token);
        return Result.success(userInfo);
    }
}
