package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表（orders）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("orders")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单编号，唯一 */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 套餐ID */
    private Long packageId;

    /** 订单金额 */
    private BigDecimal totalAmount;

    /** 实际支付金额 */
    private BigDecimal payAmount;

    /** 0待支付、1已支付、2已取消 */
    private Integer status;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 下单时间 */
    private LocalDateTime createTime;
}
