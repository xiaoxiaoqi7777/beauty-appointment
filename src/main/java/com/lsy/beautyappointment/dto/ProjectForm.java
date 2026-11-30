package com.lsy.beautyappointment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 医美项目新增/修改表单。
 */
@Data
public class ProjectForm {

    @NotNull(message = "请选择项目分类")
    private Long categoryId;

    @NotBlank(message = "请输入项目名称")
    @Size(max = 100, message = "项目名称不能超过 100 个字符")
    private String projectName;

    private String description;

    @Size(max = 255, message = "图片地址不能超过 255 个字符")
    private String image;

    @NotNull(message = "请输入项目单价")
    @DecimalMin(value = "0.00", message = "项目单价不能为负数")
    private BigDecimal price;

    @Min(value = 1, message = "服务时长至少 1 分钟")
    private Integer duration;
}
