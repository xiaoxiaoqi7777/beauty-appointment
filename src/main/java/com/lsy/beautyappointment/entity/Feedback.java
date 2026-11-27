package com.lsy.beautyappointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 反馈表（feedback）
 *
 * <p>对应数据库表结构，字段与表一一映射。</p>
 */
@Data
@TableName("feedback")
public class Feedback implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 反馈主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 关联预约ID */
    private Long appointmentId;

    /** 反馈内容 */
    private String content;

    /** 评价星级 */
    private Integer rating;

    /** 0待处理、1已处理 */
    private Integer status;

    /** 管理员回复 */
    private String reply;

    /** 创建时间 */
    private LocalDateTime createTime;
}
