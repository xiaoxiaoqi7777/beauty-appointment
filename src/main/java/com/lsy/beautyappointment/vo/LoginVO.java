package com.lsy.beautyappointment.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录结果。
 */
@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** JWT 令牌 */
    private String token;

    /** 令牌类型，前端拼在 Authorization 头里 */
    private String tokenType = "Bearer";

    /** 有效期（秒） */
    private long expiresIn;

    /** 登录用户信息 */
    private UserVO user;
}
