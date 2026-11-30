package com.lsy.beautyappointment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 批量排班表单：一次给某医生某一天设置多个时段。
 */
@Data
public class ScheduleBatchForm {

    @NotNull(message = "请选择医生")
    private Long doctorId;

    @NotNull(message = "请选择排班日期")
    private LocalDate scheduleDate;

    @NotEmpty(message = "请至少添加一个时段")
    @Valid
    private List<ScheduleSlotForm> slots;
}
