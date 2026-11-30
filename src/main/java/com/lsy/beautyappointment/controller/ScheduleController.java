package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.ScheduleBatchForm;
import com.lsy.beautyappointment.dto.ScheduleSlotForm;
import com.lsy.beautyappointment.dto.StatusForm;
import com.lsy.beautyappointment.service.ScheduleService;
import com.lsy.beautyappointment.vo.ScheduleVO;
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

import java.time.LocalDate;
import java.util.List;

/**
 * 医生排班接口。
 */
@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * 排班查询。
     *
     * @param doctorId 医生过滤
     * @param storeId  门店过滤（门店管理员会被强制收敛到本店）
     * @param dateFrom 起始日期
     * @param dateTo   截止日期
     */
    @GetMapping
    public R<List<ScheduleVO>> list(@RequestParam(required = false) Long doctorId,
                                    @RequestParam(required = false) Long storeId,
                                    @RequestParam(required = false) LocalDate dateFrom,
                                    @RequestParam(required = false) LocalDate dateTo) {
        return R.ok(scheduleService.list(doctorId, storeId, dateFrom, dateTo));
    }

    /** 批量设置某医生某天的排班 */
    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('HEAD_ADMIN', 'STORE_ADMIN')")
    public R<List<ScheduleVO>> batchCreate(@Valid @RequestBody ScheduleBatchForm form) {
        return R.ok(scheduleService.batchCreate(form));
    }

    /** 修改单个时段 */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HEAD_ADMIN', 'STORE_ADMIN')")
    public R<ScheduleVO> update(@PathVariable Long id, @Valid @RequestBody ScheduleSlotForm form) {
        return R.ok(scheduleService.update(id, form));
    }

    /** 时段启用/停用 */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('HEAD_ADMIN', 'STORE_ADMIN')")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        scheduleService.updateStatus(id, form.getStatus());
        return R.ok();
    }
}
