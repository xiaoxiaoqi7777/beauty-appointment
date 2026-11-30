package com.lsy.beautyappointment.vo;

import com.lsy.beautyappointment.entity.DoctorSchedule;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 排班展示对象，附带医生姓名与门店名称。
 */
@Data
public class ScheduleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long doctorId;
    private String doctorName;
    private Long storeId;
    private String storeName;
    private LocalDate scheduleDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxAppointments;
    private Integer status;

    public static ScheduleVO of(DoctorSchedule schedule, String doctorName, String storeName) {
        ScheduleVO vo = new ScheduleVO();
        vo.setId(schedule.getId());
        vo.setDoctorId(schedule.getDoctorId());
        vo.setDoctorName(doctorName);
        vo.setStoreId(schedule.getStoreId());
        vo.setStoreName(storeName);
        vo.setScheduleDate(schedule.getScheduleDate());
        vo.setStartTime(schedule.getStartTime());
        vo.setEndTime(schedule.getEndTime());
        vo.setMaxAppointments(schedule.getMaxAppointments());
        vo.setStatus(schedule.getStatus());
        return vo;
    }
}
