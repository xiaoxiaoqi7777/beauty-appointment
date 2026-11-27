package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户套餐表（user_package）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("user_package")
public class UserPackage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户套餐主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 购买订单ID，唯一 */
    private Long orderId;

    /** 套餐ID */
    private Long packageId;

    /** 购买时间 */
    private LocalDateTime purchaseTime;

    /** 到期时间 */
    private LocalDateTime expireTime;

    /** 0待生效、1正常、2已过期、3已失效 */
    private Integer status;
}
