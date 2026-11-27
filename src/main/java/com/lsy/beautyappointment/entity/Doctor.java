package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 医生表（doctor）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("doctor")
public class Doctor implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 医生主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属门店ID */
    private Long storeId;

    /** 医生姓名 */
    private String doctorName;

    /** 医生头像 */
    private String avatar;

    /** 医生职称 */
    private String title;

    /** 医生简介 */
    private String introduction;

    /** 联系电话 */
    private String phone;

    /** 0停用、1在职 */
    private Integer status;
}
