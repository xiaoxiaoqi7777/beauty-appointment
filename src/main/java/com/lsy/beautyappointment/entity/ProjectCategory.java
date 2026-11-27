package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 项目分类表（project_category）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("project_category")
public class ProjectCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 分类名称 */
    private String categoryName;

    /** 展示排序，数值越小越靠前 */
    private Integer sort;

    /** 0停用、1启用 */
    private Integer status;
}
