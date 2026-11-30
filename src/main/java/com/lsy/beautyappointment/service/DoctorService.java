package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.common.PageResult;
import com.lsy.beautyappointment.dto.DoctorForm;
import com.lsy.beautyappointment.entity.Doctor;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.mapper.DoctorMapper;
import com.lsy.beautyappointment.mapper.StoreMapper;
import com.lsy.beautyappointment.security.Roles;
import com.lsy.beautyappointment.security.SecurityUtils;
import com.lsy.beautyappointment.vo.DoctorVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 医生管理。
 *
 * <p>医生固定归属一个门店：门店管理员只能维护本店医生，总部可以跨店维护。</p>
 */
@Service
public class DoctorService {

    private final DoctorMapper doctorMapper;
    private final StoreMapper storeMapper;

    public DoctorService(DoctorMapper doctorMapper, StoreMapper storeMapper) {
        this.doctorMapper = doctorMapper;
        this.storeMapper = storeMapper;
    }

    /** 医生分页查询，门店管理员自动收敛到本店 */
    public PageResult<DoctorVO> page(long pageNum, long pageSize, Long storeId,
                                     String keyword, Integer status) {
        Long scopedStoreId = SecurityUtils.resolveStoreId(storeId);
        LambdaQueryWrapper<Doctor> wrapper = Wrappers.lambdaQuery();
        if (scopedStoreId != null) {
            wrapper.eq(Doctor::getStoreId, scopedStoreId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Doctor::getDoctorName, keyword.trim());
        }
        Integer effectiveStatus = status;
        if (effectiveStatus == null && Roles.CUSTOMER.equals(SecurityUtils.currentRole())) {
            effectiveStatus = 1;
        }
        if (effectiveStatus != null) {
            wrapper.eq(Doctor::getStatus, effectiveStatus);
        }
        wrapper.orderByAsc(Doctor::getStoreId).orderByAsc(Doctor::getId);

        Page<Doctor> page = doctorMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<Long, String> storeNames = loadStoreNames(page.getRecords());
        List<DoctorVO> records = page.getRecords().stream()
                .map(d -> DoctorVO.of(d, storeNames.get(d.getStoreId())))
                .toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    public DoctorVO detail(Long id) {
        Doctor doctor = require(id);
        if (Roles.STORE_ADMIN.equals(SecurityUtils.currentRole())) {
            SecurityUtils.checkStoreAccess(doctor.getStoreId());
        }
        if (Roles.CUSTOMER.equals(SecurityUtils.currentRole()) && !Integer.valueOf(1).equals(doctor.getStatus())) {
            throw new BizException("医生已停用");
        }
        Store store = storeMapper.selectById(doctor.getStoreId());
        return DoctorVO.of(doctor, store == null ? null : store.getStoreName());
    }

    @Transactional
    public DoctorVO create(DoctorForm form) {
        Long storeId = SecurityUtils.resolveStoreId(form.getStoreId());
        if (storeId == null) {
            throw new BizException("请选择所属门店");
        }
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException("门店不存在");
        }
        Doctor doctor = new Doctor();
        doctor.setStoreId(storeId);
        apply(doctor, form);
        doctor.setStatus(1);
        doctorMapper.insert(doctor);
        return DoctorVO.of(doctor, store.getStoreName());
    }

    @Transactional
    public DoctorVO update(Long id, DoctorForm form) {
        Doctor doctor = require(id);
        SecurityUtils.checkStoreAccess(doctor.getStoreId());

        // 总部可以把医生调整到其他门店；门店管理员保持原门店
        if (Roles.HEAD_ADMIN.equals(SecurityUtils.currentRole())
                && form.getStoreId() != null && !form.getStoreId().equals(doctor.getStoreId())) {
            Store target = storeMapper.selectById(form.getStoreId());
            if (target == null) {
                throw new BizException("目标门店不存在");
            }
            doctor.setStoreId(target.getId());
        }
        apply(doctor, form);
        doctorMapper.updateById(doctor);
        Store store = storeMapper.selectById(doctor.getStoreId());
        return DoctorVO.of(doctor, store == null ? null : store.getStoreName());
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        Doctor doctor = require(id);
        SecurityUtils.checkStoreAccess(doctor.getStoreId());
        doctor.setStatus(status);
        doctorMapper.updateById(doctor);
    }

    /** 校验医生存在并返回，供排班校验复用 */
    public Doctor require(Long id) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) {
            throw new BizException("医生不存在");
        }
        return doctor;
    }

    private void apply(Doctor doctor, DoctorForm form) {
        doctor.setDoctorName(form.getDoctorName().trim());
        doctor.setAvatar(form.getAvatar());
        doctor.setTitle(form.getTitle());
        doctor.setIntroduction(form.getIntroduction());
        doctor.setPhone(form.getPhone());
    }

    private Map<Long, String> loadStoreNames(List<Doctor> doctors) {
        List<Long> storeIds = doctors.stream()
                .map(Doctor::getStoreId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (storeIds.isEmpty()) {
            return Map.of();
        }
        return storeMapper.selectBatchIds(storeIds).stream()
                .collect(Collectors.toMap(Store::getId, Store::getStoreName, (a, b) -> a));
    }
}
