package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐表（package_info）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("package_info")
public class PackageInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 套餐主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 套餐名称 */
    private String packageName;

    /** 套餐介绍 */
    private String description;

    /** 套餐图片地址 */
    private String image;

    /** 套餐售价 */
    private BigDecimal price;

    /** 有效天数 */
    private Integer validityDays;

    /** 0下架、1上架 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
