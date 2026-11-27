package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 核销记录表（verification_record）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("verification_record")
public class VerificationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 核销记录主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 预约ID，唯一 */
    private Long appointmentId;

    /** 核销操作人，即店员用户ID */
    private Long operatorId;

    /** 核销时间 */
    private LocalDateTime verifyTime;

    /** 核销结果，1成功 */
    private Integer status;
}
