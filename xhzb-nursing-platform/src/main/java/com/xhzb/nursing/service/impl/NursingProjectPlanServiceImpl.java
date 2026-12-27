package com.xhzb.nursing.service.impl;

import java.util.List;
import com.xhzb.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.NursingProjectPlanMapper;
import com.xhzb.nursing.domain.NursingProjectPlan;
import com.xhzb.nursing.service.INursingProjectPlanService;

/**
 * 护理计划和项目关联表Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-27
 */
@Service
public class NursingProjectPlanServiceImpl implements INursingProjectPlanService 
{
    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    /**
     * 查询护理计划和项目关联表
     * 
     * @param id 护理计划和项目关联表主键
     * @return 护理计划和项目关联表
     */
    @Override
    public NursingProjectPlan selectNursingProjectPlanById(Long id)
    {
        return nursingProjectPlanMapper.selectNursingProjectPlanById(id);
    }

    /**
     * 查询护理计划和项目关联表列表
     * 
     * @param nursingProjectPlan 护理计划和项目关联表
     * @return 护理计划和项目关联表
     */
    @Override
    public List<NursingProjectPlan> selectNursingProjectPlanList(NursingProjectPlan nursingProjectPlan)
    {
        return nursingProjectPlanMapper.selectNursingProjectPlanList(nursingProjectPlan);
    }

    /**
     * 新增护理计划和项目关联表
     * 
     * @param nursingProjectPlan 护理计划和项目关联表
     * @return 结果
     */
    @Override
    public int insertNursingProjectPlan(NursingProjectPlan nursingProjectPlan)
    {
        nursingProjectPlan.setCreateTime(DateUtils.getNowDate());
        return nursingProjectPlanMapper.insertNursingProjectPlan(nursingProjectPlan);
    }

    /**
     * 修改护理计划和项目关联表
     * 
     * @param nursingProjectPlan 护理计划和项目关联表
     * @return 结果
     */
    @Override
    public int updateNursingProjectPlan(NursingProjectPlan nursingProjectPlan)
    {
        nursingProjectPlan.setUpdateTime(DateUtils.getNowDate());
        return nursingProjectPlanMapper.updateNursingProjectPlan(nursingProjectPlan);
    }

    /**
     * 批量删除护理计划和项目关联表
     * 
     * @param ids 需要删除的护理计划和项目关联表主键
     * @return 结果
     */
    @Override
    public int deleteNursingProjectPlanByIds(Long[] ids)
    {
        return nursingProjectPlanMapper.deleteNursingProjectPlanByIds(ids);
    }

    /**
     * 删除护理计划和项目关联表信息
     * 
     * @param id 护理计划和项目关联表主键
     * @return 结果
     */
    @Override
    public int deleteNursingProjectPlanById(Long id)
    {
        return nursingProjectPlanMapper.deleteNursingProjectPlanById(id);
    }
}
