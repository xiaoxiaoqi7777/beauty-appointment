package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户套餐项目明细表（user_package_item）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("user_package_item")
public class UserPackageItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户套餐ID */
    private Long userPackageId;

    /** 项目ID */
    private Long projectId;

    /** 项目名称快照 */
    private String projectName;

    /** 项目总次数 */
    private Integer totalCount;

    /** 项目剩余次数 */
    private Integer remainingCount;
}
