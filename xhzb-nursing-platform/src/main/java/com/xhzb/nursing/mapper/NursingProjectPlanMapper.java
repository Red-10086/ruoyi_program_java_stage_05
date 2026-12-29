package com.xhzb.nursing.mapper;

import java.util.List;
import com.xhzb.nursing.domain.NursingProjectPlan;

/**
 * 护理计划和项目关联表Mapper接口
 * 
 * @author 伍原
 * @date 2026-12-28
 */
public interface NursingProjectPlanMapper 
{
    /**
     * 查询护理计划和项目关联表
     * 
     * @param id 护理计划和项目关联表主键
     * @return 护理计划和项目关联表
     */
    public NursingProjectPlan selectNursingProjectPlanById(Long id);

    /**
     * 查询护理计划和项目关联表列表
     * 
     * @param nursingProjectPlan 护理计划和项目关联表
     * @return 护理计划和项目关联表集合
     */
    public List<NursingProjectPlan> selectNursingProjectPlanList(NursingProjectPlan nursingProjectPlan);

    /**
     * 新增护理计划和项目关联表
     * 
     * @param nursingProjectPlan 护理计划和项目关联表
     * @return 结果
     */
    public int insertNursingProjectPlan(NursingProjectPlan nursingProjectPlan);

    /**
     * 修改护理计划和项目关联表
     * 
     * @param nursingProjectPlan 护理计划和项目关联表
     * @return 结果
     */
    public int updateNursingProjectPlan(NursingProjectPlan nursingProjectPlan);

    /**
     * 删除护理计划和项目关联表
     * 
     * @param id 护理计划和项目关联表主键
     * @return 结果
     */
    public int deleteNursingProjectPlanById(Long id);

    /**
     * 批量删除护理计划和项目关联表
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteNursingProjectPlanByIds(Long[] ids);

    /** 统计护理项目被计划引用的数量 */
    public int countByProjectId(Long projectId);

    /** 一次插入多条护理项目关联 */
    public int batchInsertNursingProjectPlan(List<NursingProjectPlan> projectPlans);

    /** 删除指定计划下的全部护理项目关联 */
    public int deleteNursingProjectPlanByPlanId(Long planId);

    /** 批量删除多个计划的护理项目关联 */
    public int deleteNursingProjectPlanByPlanIds(Long[] planIds);
}
