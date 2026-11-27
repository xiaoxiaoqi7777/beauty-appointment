package com.lsy.beautyappointment.security;

import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.common.R;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具类与门店数据范围校验。
 *
 * <p>门店数据隔离统一走 {@link #resolveStoreId(Long)}：
 * 总部管理员可以查看任意门店或全部门店；门店管理员只能访问自己所属门店；
 * 顾客不参与门店范围过滤（按 user_id 过滤自己的数据）。</p>
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /** 获取当前登录用户，未登录抛 401 */
    public static LoginUser currentUser() {
        LoginUser user = currentUserOrNull();
        if (user == null) {
            throw new BizException(R.CODE_UNAUTHORIZED, "未登录或登录已过期");
        }
        return user;
    }

    /** 获取当前登录用户，未登录返回 null */
    public static LoginUser currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            return null;
        }
        return loginUser;
    }

    public static Long currentUserId() {
        return currentUser().getId();
    }

    public static String currentRole() {
        return currentUser().getRole();
    }

    public static boolean isHeadAdmin() {
        LoginUser user = currentUserOrNull();
        return user != null && Roles.HEAD_ADMIN.equals(user.getRole());
    }

    public static boolean isStoreAdmin() {
        LoginUser user = currentUserOrNull();
        return user != null && Roles.STORE_ADMIN.equals(user.getRole());
    }

    /**
     * 计算本次查询实际生效的门店范围。
     *
     * @param requested 前端传入的门店ID，可能为空
     * @return null 表示不限制门店；否则为必须限定的门店ID
     * @throws BizException 门店管理员越权访问其他门店时抛出 403
     */
    public static Long resolveStoreId(Long requested) {
        LoginUser user = currentUser();
        if (Roles.HEAD_ADMIN.equals(user.getRole())) {
            return requested;
        }
        if (Roles.STORE_ADMIN.equals(user.getRole())) {
            if (requested != null && !requested.equals(user.getStoreId())) {
                throw new BizException(R.CODE_FORBIDDEN, "无权访问其他门店的数据");
            }
            return user.getStoreId();
        }
        // 顾客：不按门店限制
        return null;
    }

    /** 校验当前用户是否有权访问指定门店，越权抛 403 */
    public static void checkStoreAccess(Long storeId) {
        resolveStoreId(storeId);
    }
}
