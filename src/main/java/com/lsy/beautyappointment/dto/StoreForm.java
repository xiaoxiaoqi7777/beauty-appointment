package com.lsy.beautyappointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 门店新增/修改表单。
 *
 * <p>营业状态通过 {@code PATCH /api/stores/{id}/status} 单独修改，不放在本表单里。</p>
 */
@Data
public class StoreForm {

    @NotBlank(message = "请输入门店名称")
    @Size(max = 100, message = "门店名称不能超过 100 个字符")
    private String storeName;

    @NotBlank(message = "请输入门店地址")
    @Size(max = 255, message = "门店地址不能超过 255 个字符")
    private String address;

    @Size(max = 20, message = "联系电话不能超过 20 个字符")
    private String phone;

    @Size(max = 100, message = "营业时间不能超过 100 个字符")
    private String businessHours;
}
