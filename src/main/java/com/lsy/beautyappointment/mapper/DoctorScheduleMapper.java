package com.lsy.beautyappointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsy.beautyappointment.entity.DoctorSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生排班表 Mapper
 */
@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {
}
