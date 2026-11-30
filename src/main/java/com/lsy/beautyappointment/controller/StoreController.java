package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.StatusForm;
import com.lsy.beautyappointment.dto.StoreForm;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 门店接口。
 *
 * <p>列表按角色自动收敛（总部全部 / 门店管理员本店 / 顾客营业中门店）；
 * 增改与启停只允许总部操作。</p>
 */
@RestController
@RequestMapping("/api/stores")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    /** 门店列表（下拉、首页展示用，数据量小不分页） */
    @GetMapping
    public R<List<Store>> list(@RequestParam(required = false) Long storeId) {
        return R.ok(storeService.list(storeId));
    }

    /** 门店详情 */
    @GetMapping("/{id}")
    public R<Store> detail(@PathVariable Long id) {
        return R.ok(storeService.detail(id));
    }

    /** 新增门店 */
    @PostMapping
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<Store> create(@Valid @RequestBody StoreForm form) {
        return R.ok(storeService.create(form));
    }

    /** 修改门店 */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<Store> update(@PathVariable Long id, @Valid @RequestBody StoreForm form) {
        return R.ok(storeService.update(id, form));
    }

    /** 启用/停业 */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        storeService.updateStatus(id, form.getStatus());
        return R.ok();
    }
}
