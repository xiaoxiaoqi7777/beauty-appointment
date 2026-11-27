package com.lsy.beautyappointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsy.beautyappointment.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生表 Mapper
 */
@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {
}
