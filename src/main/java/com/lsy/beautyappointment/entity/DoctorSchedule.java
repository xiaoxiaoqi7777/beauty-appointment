package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 医生排班表（doctor_schedule）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("doctor_schedule")
public class DoctorSchedule implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 排班主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 医生ID */
    private Long doctorId;

    /** 门店ID */
    private Long storeId;

    /** 排班日期 */
    private LocalDate scheduleDate;

    /** 开始时间 */
    private LocalTime startTime;

    /** 结束时间 */
    private LocalTime endTime;

    /** 最大预约人数 */
    private Integer maxAppointments;

    /** 0停用、1正常 */
    private Integer status;
}
