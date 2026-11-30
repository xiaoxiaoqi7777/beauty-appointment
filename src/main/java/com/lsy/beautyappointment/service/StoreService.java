package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.dto.StoreForm;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.mapper.StoreMapper;
import com.lsy.beautyappointment.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 门店管理：总部维护，门店管理员只能看本店。
 */
@Service
public class StoreService {

    private final StoreMapper storeMapper;

    public StoreService(StoreMapper storeMapper) {
        this.storeMapper = storeMapper;
    }

    /**
     * 门店列表。
     *
     * <p>总部看全部（含停业），门店管理员只看本店，顾客只看营业中的门店。</p>
     */
    public List<Store> list(Long requestedStoreId) {
        Long scopedStoreId = SecurityUtils.resolveStoreId(requestedStoreId);
        LambdaQueryWrapper<Store> wrapper = Wrappers.lambdaQuery();
        if (scopedStoreId != null) {
            wrapper.eq(Store::getId, scopedStoreId);
        } else if (!SecurityUtils.isHeadAdmin()) {
            wrapper.eq(Store::getStatus, 1);
        }
        wrapper.orderByAsc(Store::getId);
        return storeMapper.selectList(wrapper);
    }

    /** 门店详情，门店管理员只能看本店 */
    public Store detail(Long id) {
        SecurityUtils.checkStoreAccess(id);
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new BizException("门店不存在");
        }
        return store;
    }

    @Transactional
    public Store create(StoreForm form) {
        Store store = new Store();
        store.setStoreName(form.getStoreName().trim());
        store.setAddress(form.getAddress().trim());
        store.setPhone(form.getPhone());
        store.setBusinessHours(form.getBusinessHours());
        store.setStatus(1);
        store.setCreateTime(LocalDateTime.now());
        storeMapper.insert(store);
        return store;
    }

    @Transactional
    public Store update(Long id, StoreForm form) {
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new BizException("门店不存在");
        }
        store.setStoreName(form.getStoreName().trim());
        store.setAddress(form.getAddress().trim());
        store.setPhone(form.getPhone());
        store.setBusinessHours(form.getBusinessHours());
        storeMapper.updateById(store);
        return store;
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new BizException("门店不存在");
        }
        store.setStatus(status);
        storeMapper.updateById(store);
    }
}
