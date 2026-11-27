package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目表（project）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("project")
public class Project implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 项目主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 项目分类ID */
    private Long categoryId;

    /** 项目名称 */
    private String projectName;

    /** 项目介绍 */
    private String description;

    /** 项目图片地址 */
    private String image;

    /** 项目单价 */
    private BigDecimal price;

    /** 服务时长，单位分钟 */
    private Integer duration;

    /** 0下架、1上架 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
