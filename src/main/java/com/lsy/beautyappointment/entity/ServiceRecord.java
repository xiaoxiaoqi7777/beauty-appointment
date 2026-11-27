package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消费记录表（service_record）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("service_record")
public class ServiceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 消费记录主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 预约ID，唯一 */
    private Long appointmentId;

    /** 用户套餐项目ID */
    private Long userPackageItemId;

    /** 项目ID */
    private Long projectId;

    /** 消费门店ID */
    private Long storeId;

    /** 服务医生ID */
    private Long doctorId;

    /** 本次消费次数 */
    private Integer consumeCount;

    /** 服务时间 */
    private LocalDateTime serviceTime;
}
