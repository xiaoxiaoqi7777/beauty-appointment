package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约表（appointment）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("appointment")
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 预约主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 预约编号，唯一 */
    private String appointmentNo;

    /** 用户ID */
    private Long userId;

    /** 用户套餐项目ID */
    private Long userPackageItemId;

    /** 预约项目ID */
    private Long projectId;

    /** 预约门店ID */
    private Long storeId;

    /** 医生ID */
    private Long doctorId;

    /** 排班ID */
    private Long scheduleId;

    /** 预约时间 */
    private LocalDateTime appointmentTime;

    /** 唯一核销令牌 */
    private String qrCodeToken;

    /** 0待确认、1已预约、2已取消、3已完成 */
    private Integer status;

    /** 预约备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
