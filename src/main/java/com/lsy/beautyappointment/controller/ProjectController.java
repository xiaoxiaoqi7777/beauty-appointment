package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.PageResult;
import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.ProjectForm;
import com.lsy.beautyappointment.dto.StatusForm;
import com.lsy.beautyappointment.service.ProjectService;
import com.lsy.beautyappointment.vo.ProjectVO;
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
 * 医美项目接口。
 *
 * <p>浏览类接口所有登录用户可用，维护类接口只允许总部。</p>
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** 项目分页查询 */
    @GetMapping
    public R<PageResult<ProjectVO>> page(@RequestParam(defaultValue = "1") long pageNum,
                                         @RequestParam(defaultValue = "10") long pageSize,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Integer status) {
        return R.ok(projectService.page(pageNum, pageSize, categoryId, keyword, status));
    }

    /** 项目详情 */
    @GetMapping("/{id}")
    public R<ProjectVO> detail(@PathVariable Long id) {
        return R.ok(projectService.detail(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<ProjectVO> create(@Valid @RequestBody ProjectForm form) {
        return R.ok(projectService.create(form));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<ProjectVO> update(@PathVariable Long id, @Valid @RequestBody ProjectForm form) {
        return R.ok(projectService.update(id, form));
    }

    /** 上架/下架 */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        projectService.updateStatus(id, form.getStatus());
        return R.ok();
    }
}
