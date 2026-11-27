package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 套餐项目关联表（package_project）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("package_project")
public class PackageProject implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 套餐ID */
    private Long packageId;

    /** 项目ID */
    private Long projectId;

    /** 该项目包含次数 */
    private Integer quantity;
}
