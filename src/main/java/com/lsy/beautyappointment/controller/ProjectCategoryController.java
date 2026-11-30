package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.dto.CategoryForm;
import com.lsy.beautyappointment.dto.StatusForm;
import com.lsy.beautyappointment.entity.ProjectCategory;
import com.lsy.beautyappointment.service.ProjectCategoryService;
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
 * 项目分类接口。
 */
@RestController
@RequestMapping("/api/project-categories")
public class ProjectCategoryController {

    private final ProjectCategoryService categoryService;

    public ProjectCategoryController(ProjectCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** 分类列表，按排序值升序 */
    @GetMapping
    public R<List<ProjectCategory>> list(@RequestParam(required = false) Integer status) {
        return R.ok(categoryService.list(status));
    }

    @PostMapping
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<ProjectCategory> create(@Valid @RequestBody CategoryForm form) {
        return R.ok(categoryService.create(form));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<ProjectCategory> update(@PathVariable Long id, @Valid @RequestBody CategoryForm form) {
        return R.ok(categoryService.update(id, form));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusForm form) {
        categoryService.updateStatus(id, form.getStatus());
        return R.ok();
    }
}
