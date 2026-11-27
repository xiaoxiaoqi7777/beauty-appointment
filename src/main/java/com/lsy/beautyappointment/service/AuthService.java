package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.LoginRequest;
import com.lsy.beautyappointment.dto.RegisterRequest;
import com.lsy.beautyappointment.entity.SysUser;
import com.lsy.beautyappointment.mapper.SysUserMapper;
import com.lsy.beautyappointment.security.JwtUtil;
import com.lsy.beautyappointment.security.LoginUser;
import com.lsy.beautyappointment.security.Roles;
import com.lsy.beautyappointment.security.SecurityUtils;
import com.lsy.beautyappointment.vo.LoginVO;
import com.lsy.beautyappointment.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 认证业务：注册、登录、获取当前用户。
 */
@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(SysUserMapper sysUserMapper, UserService userService,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.sysUserMapper = sysUserMapper;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 用户端注册，角色固定为普通顾客，注册成功后直接返回可用的登录令牌。
     */
    @Transactional
    public LoginVO register(RegisterRequest request) {
        Long exists = sysUserMapper.selectCount(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, request.getUsername()));
        if (exists != null && exists > 0) {
            throw new BizException("账号已存在，请更换账号");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setPhone(StringUtils.hasText(request.getPhone()) ? request.getPhone() : null);
        user.setRole(Roles.CUSTOMER);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        sysUserMapper.insert(user);

        return buildLoginVO(user);
    }

    /**
     * 账号密码登录。
     *
     * <p>账号不存在与密码错误返回同一提示，避免被用来枚举账号是否存在。</p>
     */
    public LoginVO login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        return buildLoginVO(user);
    }

    /** 当前登录用户信息 */
    public UserVO currentUser() {
        SysUser user = sysUserMapper.selectById(SecurityUtils.currentUserId());
        if (user == null) {
            throw new BizException(R.CODE_UNAUTHORIZED, "账号不存在");
        }
        return userService.toVO(user);
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(),
                user.getNickname(), user.getRole(), user.getStoreId());
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generate(loginUser));
        vo.setExpiresIn(jwtUtil.getExpireMillis() / 1000);
        vo.setUser(userService.toVO(user));
        return vo;
    }
}
