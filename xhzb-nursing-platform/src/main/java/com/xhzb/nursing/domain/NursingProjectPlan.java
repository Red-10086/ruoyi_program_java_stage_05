package com.xhzb.nursing.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.xhzb.common.annotation.Excel;
import com.xhzb.common.core.domain.BaseEntity;

/**
 * 护理计划和项目关联表对象 nursing_project_plan
 * 
 * @author 伍原
 * @date 2026-12-28
 */
public class NursingProjectPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 计划id */
    private Long planId;

    /** 项目id */
    private Long projectId;

    /** 计划执行时间 */
    private String executeTime;

    /** 执行周期 */
    private Integer executeCycle;

    /** 执行频次 */
    private Integer executeFrequency;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setPlanId(Long planId) 
    {
        this.planId = planId;
    }

    public Long getPlanId() 
    {
        return planId;
    }

    public void setProjectId(Long projectId) 
    {
        this.projectId = projectId;
    }

    public Long getProjectId() 
    {
        return projectId;
    }

    public void setExecuteTime(String executeTime) 
    {
        this.executeTime = executeTime;
    }

    public String getExecuteTime() 
    {
        return executeTime;
    }

    public void setExecuteCycle(Integer executeCycle) 
    {
        this.executeCycle = executeCycle;
    }

    public Integer getExecuteCycle() 
    {
        return executeCycle;
    }

    public void setExecuteFrequency(Integer executeFrequency) 
    {
        this.executeFrequency = executeFrequency;
    }

    public Integer getExecuteFrequency() 
    {
        return executeFrequency;
    }

    /** 护理项目名称（联合查询回显） */
    private String projectName;

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("projectName", getProjectName())
            .append("id", getId())
            .append("planId", getPlanId())
            .append("projectId", getProjectId())
            .append("executeTime", getExecuteTime())
            .append("executeCycle", getExecuteCycle())
            .append("executeFrequency", getExecuteFrequency())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .append("remark", getRemark())
            .toString();
    }
}
