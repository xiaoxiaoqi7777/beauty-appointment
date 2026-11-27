package com.lsy.beautyappointment.vo;

import com.lsy.beautyappointment.entity.SysUser;
import com.lsy.beautyappointment.security.Roles;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户展示对象。
 *
 * <p>只包含前端需要的字段，绝不返回 {@code password}。</p>
 */
@Data
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String avatar;
    private String role;
    private String roleName;
    private Long storeId;
    private String storeName;
    private Integer status;
    private LocalDateTime createTime;

    public static UserVO of(SysUser user, String storeName) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setRoleName(Roles.label(user.getRole()));
        vo.setStoreId(user.getStoreId());
        vo.setStoreName(storeName);
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
