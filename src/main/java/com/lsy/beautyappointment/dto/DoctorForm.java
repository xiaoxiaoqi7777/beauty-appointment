package com.lsy.beautyappointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 医生新增/修改表单。
 *
 * <p>门店管理员新增时不需要传 {@code storeId}，服务端会强制改成本店；
 * 总部管理员可以指定门店。</p>
 */
@Data
public class DoctorForm {

    /** 所属门店，总部管理员填写；门店管理员忽略此字段 */
    private Long storeId;

    @NotBlank(message = "请输入医生姓名")
    @Size(max = 50, message = "医生姓名不能超过 50 个字符")
    private String doctorName;

    @Size(max = 255, message = "头像地址不能超过 255 个字符")
    private String avatar;

    @Size(max = 50, message = "职称不能超过 50 个字符")
    private String title;

    private String introduction;

    @Size(max = 20, message = "联系电话不能超过 20 个字符")
    private String phone;
}
