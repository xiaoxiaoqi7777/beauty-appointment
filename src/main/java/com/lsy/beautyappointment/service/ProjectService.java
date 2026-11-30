package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.common.PageResult;
import com.lsy.beautyappointment.dto.ProjectForm;
import com.lsy.beautyappointment.entity.Project;
import com.lsy.beautyappointment.entity.ProjectCategory;
import com.lsy.beautyappointment.mapper.ProjectCategoryMapper;
import com.lsy.beautyappointment.mapper.ProjectMapper;
import com.lsy.beautyappointment.security.Roles;
import com.lsy.beautyappointment.security.SecurityUtils;
import com.lsy.beautyappointment.vo.ProjectVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 医美项目管理。
 *
 * <p>项目由总部统一维护，对所有门店通用；顾客只能看到上架项目。</p>
 */
@Service
public class ProjectService {

    private final ProjectMapper projectMapper;
    private final ProjectCategoryMapper categoryMapper;

    public ProjectService(ProjectMapper projectMapper, ProjectCategoryMapper categoryMapper) {
        this.projectMapper = projectMapper;
        this.categoryMapper = categoryMapper;
    }

    /** 项目分页查询 */
    public PageResult<ProjectVO> page(long pageNum, long pageSize, Long categoryId,
                                      String keyword, Integer status) {
        LambdaQueryWrapper<Project> wrapper = Wrappers.lambdaQuery();
        if (categoryId != null) {
            wrapper.eq(Project::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Project::getProjectName, keyword.trim());
        }
        Integer effectiveStatus = status;
        if (effectiveStatus == null && Roles.CUSTOMER.equals(SecurityUtils.currentRole())) {
            // 顾客只看上架项目
            effectiveStatus = 1;
        }
        if (effectiveStatus != null) {
            wrapper.eq(Project::getStatus, effectiveStatus);
        }
        wrapper.orderByAsc(Project::getCategoryId).orderByAsc(Project::getId);

        Page<Project> page = projectMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<Long, String> categoryNames = loadCategoryNames(page.getRecords());
        List<ProjectVO> records = page.getRecords().stream()
                .map(p -> ProjectVO.of(p, categoryNames.get(p.getCategoryId())))
                .toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    public ProjectVO detail(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        if (Roles.CUSTOMER.equals(SecurityUtils.currentRole()) && !Integer.valueOf(1).equals(project.getStatus())) {
            throw new BizException("项目已下架");
        }
        ProjectCategory category = categoryMapper.selectById(project.getCategoryId());
        return ProjectVO.of(project, category == null ? null : category.getCategoryName());
    }

    @Transactional
    public ProjectVO create(ProjectForm form) {
        requireCategory(form.getCategoryId());
        Project project = new Project();
        apply(project, form);
        project.setStatus(1);
        project.setCreateTime(LocalDateTime.now());
        projectMapper.insert(project);
        return ProjectVO.of(project, categoryMapper.selectById(project.getCategoryId()).getCategoryName());
    }

    @Transactional
    public ProjectVO update(Long id, ProjectForm form) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        requireCategory(form.getCategoryId());
        apply(project, form);
        projectMapper.updateById(project);
        ProjectCategory category = categoryMapper.selectById(project.getCategoryId());
        return ProjectVO.of(project, category == null ? null : category.getCategoryName());
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        project.setStatus(status);
        projectMapper.updateById(project);
    }

    private void apply(Project project, ProjectForm form) {
        project.setCategoryId(form.getCategoryId());
        project.setProjectName(form.getProjectName().trim());
        project.setDescription(form.getDescription());
        project.setImage(form.getImage());
        project.setPrice(form.getPrice());
        project.setDuration(form.getDuration());
    }

    private void requireCategory(Long categoryId) {
        ProjectCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException("项目分类不存在");
        }
    }

    private Map<Long, String> loadCategoryNames(List<Project> projects) {
        List<Long> ids = projects.stream()
                .map(Project::getCategoryId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return categoryMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(ProjectCategory::getId, ProjectCategory::getCategoryName, (a, b) -> a));
    }
}
