package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 门店表（store）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("store")
public class Store implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 门店主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 门店名称 */
    private String storeName;

    /** 门店地址 */
    private String address;

    /** 联系电话 */
    private String phone;

    /** 营业时间 */
    private String businessHours;

    /** 0停业、1营业 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
