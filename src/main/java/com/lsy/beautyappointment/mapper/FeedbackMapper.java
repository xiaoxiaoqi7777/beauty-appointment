package com.lsy.beautyappointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsy.beautyappointment.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;

/**
 * 反馈表 Mapper
 */
@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {
}
