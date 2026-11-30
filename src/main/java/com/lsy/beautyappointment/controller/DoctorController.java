package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.PageResult;
import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.DoctorForm;
import com.lsy.beautyappointment.dto.StatusForm;
import com.lsy.beautyappointment.service.DoctorService;
import com.lsy.beautyappointment.vo.DoctorVO;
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

/**
 * 医生接口。
 *
 * <p>浏览类接口所有登录用户可用；维护类接口允许总部与门店管理员，
 * 门店管理员的门店范围由服务层强制收敛。</p>
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public R<PageResult<DoctorVO>> page(@RequestParam(defaultValue = "1") long pageNum,
                                        @RequestParam(defaultValue = "10") long pageSize,
                                        @RequestParam(required = false) Long storeId,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Integer status) {
        return R.ok(doctorService.page(pageNum, pageSize, storeId, keyword, status));
    }

    @GetMapping("/{id}")
    public R<DoctorVO> detail(@PathVariable Long id) {
        return R.ok(doctorService.detail(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HEAD_ADMIN', 'STORE_ADMIN')")
    public R<DoctorVO> create(@Valid @RequestBody DoctorForm form) {
        return R.ok(doctorService.create(form));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HEAD_ADMIN', 'STORE_ADMIN')")
    public R<DoctorVO> update(@PathVariable Long id, @Valid @RequestBody DoctorForm form) {
        return R.ok(doctorService.update(id, form));
    }

    /** 在职/停用 */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('HEAD_ADMIN', 'STORE_ADMIN')")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        doctorService.updateStatus(id, form.getStatus());
        return R.ok();
    }
}
