package com.lsy.beautyappointment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

/**
 * 单个排班时段。
 */
@Data
public class ScheduleSlotForm {

    @NotNull(message = "请选择开始时间")
    private LocalTime startTime;

    @NotNull(message = "请选择结束时间")
    private LocalTime endTime;

    @NotNull(message = "请输入最大预约人数")
    @Min(value = 1, message = "最大预约人数至少为 1")
    @Max(value = 200, message = "最大预约人数不能超过 200")
    private Integer maxAppointments;
}
