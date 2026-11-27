package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.LoginRequest;
import com.lsy.beautyappointment.dto.RegisterRequest;
import com.lsy.beautyappointment.service.AuthService;
import com.lsy.beautyappointment.vo.LoginVO;
import com.lsy.beautyappointment.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 *
 * <p>{@code /api/auth/register} 与 {@code /api/auth/login} 免登录，
 * {@code /api/auth/me} 需要携带令牌。</p>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 用户注册 */
    @PostMapping("/register")
    public R<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return R.ok(authService.register(request));
    }

    /** 账号密码登录 */
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return R.ok(authService.login(request));
    }

    /** 获取当前登录用户 */
    @GetMapping("/me")
    public R<UserVO> me() {
        return R.ok(authService.currentUser());
    }
}
