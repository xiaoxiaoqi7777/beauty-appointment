package com.lsy.beautyappointment.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 登录用户上下文。
 *
 * <p>解析 JWT 后放进行 {@code SecurityContext} 的 principal，
 * 后续业务代码通过 {@link SecurityUtils} 获取，不用再查库。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 角色编码：CUSTOMER / STORE_ADMIN / HEAD_ADMIN */
    private String role;

    /** 所属门店ID，顾客与总部管理员为空 */
    private Long storeId;
}
