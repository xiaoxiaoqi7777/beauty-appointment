package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lsy.beautyappointment.common.BizException;
import com.lsy.beautyappointment.dto.CategoryForm;
import com.lsy.beautyappointment.entity.ProjectCategory;
import com.lsy.beautyappointment.mapper.ProjectCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 项目分类管理。
 */
@Service
public class ProjectCategoryService {

    private final ProjectCategoryMapper categoryMapper;

    public ProjectCategoryService(ProjectCategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /** 分类列表，按 sort 升序；顾客只看到启用中的分类 */
    public List<ProjectCategory> list(Integer status) {
        LambdaQueryWrapper<ProjectCategory> wrapper = Wrappers.lambdaQuery();
        if (status != null) {
            wrapper.eq(ProjectCategory::getStatus, status);
        }
        wrapper.orderByAsc(ProjectCategory::getSort).orderByAsc(ProjectCategory::getId);
        return categoryMapper.selectList(wrapper);
    }

    @Transactional
    public ProjectCategory create(CategoryForm form) {
        ProjectCategory category = new ProjectCategory();
        category.setCategoryName(form.getCategoryName().trim());
        category.setSort(form.getSort() == null ? 0 : form.getSort());
        category.setStatus(1);
        categoryMapper.insert(category);
        return category;
    }

    @Transactional
    public ProjectCategory update(Long id, CategoryForm form) {
        ProjectCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("分类不存在");
        }
        category.setCategoryName(form.getCategoryName().trim());
        category.setSort(form.getSort() == null ? 0 : form.getSort());
        categoryMapper.updateById(category);
        return category;
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        ProjectCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("分类不存在");
        }
        category.setStatus(status);
        categoryMapper.updateById(category);
    }

    /** 校验分类存在，供项目保存时复用 */
    public ProjectCategory requireById(Long id) {
        ProjectCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("项目分类不存在");
        }
        return category;
    }
}
