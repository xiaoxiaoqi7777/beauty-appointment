package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户表（sys_user）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 登录账号，唯一 */
    private String username;

    /** 加密后的登录密码 */
    private String password;

    /** 用户昵称或姓名 */
    private String nickname;

    /** 手机号码 */
    private String phone;

    /** 头像地址 */
    private String avatar;

    /** 角色：CUSTOMER、STORE_ADMIN、HEAD_ADMIN */
    private String role;

    /** 所属门店ID，顾客及总部管理员为空 */
    private Long storeId;

    /** 账号状态：0禁用、1启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
