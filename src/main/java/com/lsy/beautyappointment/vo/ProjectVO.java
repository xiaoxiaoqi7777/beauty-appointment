package com.lsy.beautyappointment.vo;

import com.lsy.beautyappointment.entity.Project;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目展示对象，附带分类名称，前端列表不用再查一次分类。
 */
@Data
public class ProjectVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String projectName;
    private String description;
    private String image;
    private BigDecimal price;
    private Integer duration;
    private Integer status;
    private LocalDateTime createTime;

    public static ProjectVO of(Project project, String categoryName) {
        ProjectVO vo = new ProjectVO();
        vo.setId(project.getId());
        vo.setCategoryId(project.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setProjectName(project.getProjectName());
        vo.setDescription(project.getDescription());
        vo.setImage(project.getImage());
        vo.setPrice(project.getPrice());
        vo.setDuration(project.getDuration());
        vo.setStatus(project.getStatus());
        vo.setCreateTime(project.getCreateTime());
        return vo;
    }
}
