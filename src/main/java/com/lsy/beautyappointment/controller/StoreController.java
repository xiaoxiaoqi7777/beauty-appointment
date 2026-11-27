package com.lsy.beautyappointment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.mapper.StoreMapper;
import com.lsy.beautyappointment.security.SecurityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 门店查询接口。
 *
 * <p>这个接口同时是门店数据隔离的落点：
 * 总部管理员可看全部门店，门店管理员只能看到自己门店，
 * 顾客只能看到营业中的门店。</p>
 */
@RestController
@RequestMapping("/api/stores")
public class StoreController {

    private final StoreMapper storeMapper;

    public StoreController(StoreMapper storeMapper) {
        this.storeMapper = storeMapper;
    }

    /**
     * 门店列表。
     *
     * @param storeId 可选，总部管理员可用于筛选指定门店；门店管理员传其他门店会被拒绝
     */
    @GetMapping
    public R<List<Store>> list(@RequestParam(required = false) Long storeId) {
        Long scopedStoreId = SecurityUtils.resolveStoreId(storeId);

        LambdaQueryWrapper<Store> wrapper = Wrappers.lambdaQuery();
        if (scopedStoreId != null) {
            wrapper.eq(Store::getId, scopedStoreId);
        } else if (!SecurityUtils.isHeadAdmin()) {
            // 顾客：只看营业中的门店
            wrapper.eq(Store::getStatus, 1);
        }
        wrapper.orderByAsc(Store::getId);
        return R.ok(storeMapper.selectList(wrapper));
    }
}
