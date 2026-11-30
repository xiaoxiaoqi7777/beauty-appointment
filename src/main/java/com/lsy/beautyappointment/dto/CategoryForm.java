package com.lsy.beautyappointment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目分类新增/修改表单。
 */
@Data
public class CategoryForm {

    @NotBlank(message = "请输入分类名称")
    @Size(max = 50, message = "分类名称不能超过 50 个字符")
    private String categoryName;

    @Min(value = 0, message = "排序值不能为负数")
    @Max(value = 9999, message = "排序值不能超过 9999")
    private Integer sort = 0;
}
