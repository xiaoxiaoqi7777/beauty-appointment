package com.lsy.beautyappointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsy.beautyappointment.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预约表 Mapper
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}
