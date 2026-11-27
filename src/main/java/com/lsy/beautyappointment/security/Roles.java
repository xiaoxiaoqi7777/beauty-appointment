package com.lsy.beautyappointment.security;

/**
 * 角色编码常量。
 *
 * <p>与 {@code sys_user.role} 字段取值保持一致，避免业务代码里散落字符串。</p>
 */
public final class Roles {

    /** 普通顾客 */
    public static final String CUSTOMER = "CUSTOMER";
    /** 门店管理员 */
    public static final String STORE_ADMIN = "STORE_ADMIN";
    /** 总部管理员 */
    public static final String HEAD_ADMIN = "HEAD_ADMIN";

    private Roles() {
    }

    public static boolean isValid(String role) {
        return CUSTOMER.equals(role) || STORE_ADMIN.equals(role) || HEAD_ADMIN.equals(role);
    }

    /** 角色中文名，用于返回给前端展示 */
    public static String label(String role) {
        if (role == null) {
            return "";
        }
        return switch (role) {
            case CUSTOMER -> "普通顾客";
            case STORE_ADMIN -> "门店管理员";
            case HEAD_ADMIN -> "总部管理员";
            default -> role;
        };
    }
}
