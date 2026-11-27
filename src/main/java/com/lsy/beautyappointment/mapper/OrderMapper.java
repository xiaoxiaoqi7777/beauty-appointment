package com.lsy.beautyappointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsy.beautyappointment.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单表 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
