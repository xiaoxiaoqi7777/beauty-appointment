package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.dto.ScheduleBatchForm;
import com.lsy.beautyappointment.dto.ScheduleSlotForm;
import com.lsy.beautyappointment.entity.Doctor;
import com.lsy.beautyappointment.entity.DoctorSchedule;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.mapper.DoctorMapper;
import com.lsy.beautyappointment.mapper.DoctorScheduleMapper;
import com.lsy.beautyappointment.mapper.StoreMapper;
import com.lsy.beautyappointment.security.Roles;
import com.lsy.beautyappointment.security.SecurityUtils;
import com.lsy.beautyappointment.vo.ScheduleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 医生排班管理。
 *
 * <p>同一医生同一天同一开始时间只允许存在一条排班（数据库层面未设唯一索引，
 * 由本服务在事务内校验，与设计文档第五节的联合索引保持一致）。</p>
 */
@Service
public class ScheduleService {

    private final DoctorScheduleMapper scheduleMapper;
    private final DoctorMapper doctorMapper;
    private final StoreMapper storeMapper;

    public ScheduleService(DoctorScheduleMapper scheduleMapper, DoctorMapper doctorMapper,
                           StoreMapper storeMapper) {
        this.scheduleMapper = scheduleMapper;
        this.doctorMapper = doctorMapper;
        this.storeMapper = storeMapper;
    }

    /** 排班查询，可按医生、门店、日期区间过滤 */
    public List<ScheduleVO> list(Long doctorId, Long storeId, LocalDate dateFrom, LocalDate dateTo) {
        Long scopedStoreId = SecurityUtils.resolveStoreId(storeId);
        LambdaQueryWrapper<DoctorSchedule> wrapper = Wrappers.lambdaQuery();
        if (doctorId != null) {
            wrapper.eq(DoctorSchedule::getDoctorId, doctorId);
        }
        if (scopedStoreId != null) {
            wrapper.eq(DoctorSchedule::getStoreId, scopedStoreId);
        }
        if (dateFrom != null) {
            wrapper.ge(DoctorSchedule::getScheduleDate, dateFrom);
        }
        if (dateTo != null) {
            wrapper.le(DoctorSchedule::getScheduleDate, dateTo);
        }
        if (Roles.CUSTOMER.equals(SecurityUtils.currentRole())) {
            wrapper.eq(DoctorSchedule::getStatus, 1);
        }
        wrapper.orderByAsc(DoctorSchedule::getScheduleDate).orderByAsc(DoctorSchedule::getStartTime);

        List<DoctorSchedule> schedules = scheduleMapper.selectList(wrapper);
        Map<Long, String> doctorNames = loadDoctorNames(schedules);
        Map<Long, String> storeNames = loadStoreNames(schedules);
        return schedules.stream()
                .map(s -> ScheduleVO.of(s, doctorNames.get(s.getDoctorId()), storeNames.get(s.getStoreId())))
                .toList();
    }

    /** 批量设置某医生某天的时段 */
    @Transactional
    public List<ScheduleVO> batchCreate(ScheduleBatchForm form) {
        Doctor doctor = doctorMapper.selectById(form.getDoctorId());
        if (doctor == null) {
            throw new BizException("医生不存在");
        }
        SecurityUtils.checkStoreAccess(doctor.getStoreId());

        List<ScheduleSlotForm> slots = form.getSlots();
        for (ScheduleSlotForm slot : slots) {
            if (!slot.getEndTime().isAfter(slot.getStartTime())) {
                throw new BizException("结束时间必须晚于开始时间：" + slot.getStartTime());
            }
        }

        // 表单内部重复
        Set<LocalTime> submitted = new HashSet<>();
        for (ScheduleSlotForm slot : slots) {
            if (!submitted.add(slot.getStartTime())) {
                throw new BizException("提交的时段重复：" + slot.getStartTime());
            }
        }

        // 与库里已有排班冲突
        List<DoctorSchedule> existing = scheduleMapper.selectList(Wrappers.<DoctorSchedule>lambdaQuery()
                .eq(DoctorSchedule::getDoctorId, doctor.getId())
                .eq(DoctorSchedule::getScheduleDate, form.getScheduleDate()));
        Set<LocalTime> taken = existing.stream().map(DoctorSchedule::getStartTime).collect(Collectors.toSet());
        List<String> conflicts = slots.stream()
                .map(ScheduleSlotForm::getStartTime)
                .filter(taken::contains)
                .map(t -> t + " 已有排班")
                .toList();
        if (!conflicts.isEmpty()) {
            throw new BizException("排班冲突：" + String.join("，", conflicts));
        }

        List<DoctorSchedule> saved = new ArrayList<>();
        for (ScheduleSlotForm slot : slots) {
            DoctorSchedule schedule = new DoctorSchedule();
            schedule.setDoctorId(doctor.getId());
            schedule.setStoreId(doctor.getStoreId());
            schedule.setScheduleDate(form.getScheduleDate());
            schedule.setStartTime(slot.getStartTime());
            schedule.setEndTime(slot.getEndTime());
            schedule.setMaxAppointments(slot.getMaxAppointments());
            schedule.setStatus(1);
            scheduleMapper.insert(schedule);
            saved.add(schedule);
        }

        Store store = storeMapper.selectById(doctor.getStoreId());
        String storeName = store == null ? null : store.getStoreName();
        return saved.stream()
                .map(s -> ScheduleVO.of(s, doctor.getDoctorName(), storeName))
                .toList();
    }

    /** 修改单个时段 */
    @Transactional
    public ScheduleVO update(Long id, ScheduleSlotForm form) {
        DoctorSchedule schedule = require(id);
        SecurityUtils.checkStoreAccess(schedule.getStoreId());

        if (!form.getEndTime().isAfter(form.getStartTime())) {
            throw new BizException("结束时间必须晚于开始时间");
        }
        if (!form.getStartTime().equals(schedule.getStartTime())) {
            Long duplicated = scheduleMapper.selectCount(Wrappers.<DoctorSchedule>lambdaQuery()
                    .eq(DoctorSchedule::getDoctorId, schedule.getDoctorId())
                    .eq(DoctorSchedule::getScheduleDate, schedule.getScheduleDate())
                    .eq(DoctorSchedule::getStartTime, form.getStartTime())
                    .ne(DoctorSchedule::getId, id));
            if (duplicated != null && duplicated > 0) {
                throw new BizException("该时段已存在排班：" + form.getStartTime());
            }
        }
        schedule.setStartTime(form.getStartTime());
        schedule.setEndTime(form.getEndTime());
        schedule.setMaxAppointments(form.getMaxAppointments());
        scheduleMapper.updateById(schedule);

        Doctor doctor = doctorMapper.selectById(schedule.getDoctorId());
        Store store = storeMapper.selectById(schedule.getStoreId());
        return ScheduleVO.of(schedule, doctor == null ? null : doctor.getDoctorName(),
                store == null ? null : store.getStoreName());
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        DoctorSchedule schedule = require(id);
        SecurityUtils.checkStoreAccess(schedule.getStoreId());
        schedule.setStatus(status);
        scheduleMapper.updateById(schedule);
    }

    private DoctorSchedule require(Long id) {
        DoctorSchedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BizException("排班不存在");
        }
        return schedule;
    }

    private Map<Long, String> loadDoctorNames(List<DoctorSchedule> schedules) {
        List<Long> ids = schedules.stream().map(DoctorSchedule::getDoctorId)
                .filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return doctorMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Doctor::getId, Doctor::getDoctorName, (a, b) -> a));
    }

    private Map<Long, String> loadStoreNames(List<DoctorSchedule> schedules) {
        List<Long> ids = schedules.stream().map(DoctorSchedule::getStoreId)
                .filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return storeMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Store::getId, Store::getStoreName, (a, b) -> a));
    }
}
