package com.xhzb.nursing.service.impl;

import java.util.Date;
import java.util.List;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.domain.NursingProjectPlan;
import com.xhzb.nursing.mapper.NursingPlanMapper;
import com.xhzb.nursing.mapper.NursingLevelMapper;
import com.xhzb.nursing.mapper.NursingProjectPlanMapper;
import com.xhzb.nursing.service.INursingPlanService;

/**
 * 护理计划业务：计划主表和项目关联在同一事务内保存。
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService
{
    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    @Autowired
    private NursingLevelMapper nursingLevelMapper;

    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        return nursingPlanMapper.selectNursingPlanById(id);
    }

    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan)
    {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    @Override
    public List<NursingPlan> selectNursingPlanOptions(Long levelId)
    {
        return nursingPlanMapper.selectNursingPlanOptions(levelId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertNursingPlan(NursingPlan nursingPlan)
    {
        validate(nursingPlan);
        Date now = DateUtils.getNowDate();
        nursingPlan.setCreateTime(now);
        int rows = nursingPlanMapper.insertNursingPlan(nursingPlan);
        batchInsert(nursingPlan, now, nursingPlan.getCreateBy());
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNursingPlan(NursingPlan nursingPlan)
    {
        if (nursingPlan.getId() == null)
        {
            throw new ServiceException("护理计划编号不能为空");
        }
        validate(nursingPlan);
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.updateNursingPlan(nursingPlan);
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(nursingPlan.getId());
        batchInsert(nursingPlan, nursingPlan.getUpdateTime(), nursingPlan.getUpdateBy());
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNursingPlanByIds(Long[] ids)
    {
        ensurePlansNotBound(ids);
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanIds(ids);
        return nursingPlanMapper.deleteNursingPlanByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNursingPlanById(Long id)
    {
        ensurePlansNotBound(new Long[] { id });
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(id);
        return nursingPlanMapper.deleteNursingPlanById(id);
    }

    private void ensurePlansNotBound(Long[] ids)
    {
        for (Long id : ids)
        {
            if (nursingLevelMapper.countByPlanId(id, null) > 0)
            {
                throw new ServiceException("护理计划已绑定护理等级，请先删除或调整对应等级");
            }
        }
    }

    private void validate(NursingPlan plan)
    {
        if (StringUtils.isBlank(plan.getPlanName()))
        {
            throw new ServiceException("护理计划名称不能为空");
        }
        if (plan.getStatus() == null)
        {
            throw new ServiceException("护理计划状态不能为空");
        }
        if (plan.getProjectPlans() == null)
        {
            return;
        }
        for (NursingProjectPlan item : plan.getProjectPlans())
        {
            if (item.getProjectId() == null)
            {
                throw new ServiceException("请选择护理项目");
            }
            if (StringUtils.isBlank(item.getExecuteTime()))
            {
                throw new ServiceException("请填写期望服务时间");
            }
            if (item.getExecuteCycle() == null || item.getExecuteCycle() < 0 || item.getExecuteCycle() > 2)
            {
                throw new ServiceException("执行周期只能为每日、每周或每月");
            }
            if (item.getExecuteFrequency() == null || item.getExecuteFrequency() < 1)
            {
                throw new ServiceException("执行频次必须大于等于 1");
            }
        }
    }

    private void batchInsert(NursingPlan plan, Date now, String operator)
    {
        List<NursingProjectPlan> projectPlans = plan.getProjectPlans();
        if (projectPlans == null || projectPlans.isEmpty())
        {
            return;
        }
        for (NursingProjectPlan item : projectPlans)
        {
            item.setId(null);
            item.setPlanId(plan.getId());
            item.setCreateTime(now);
            item.setCreateBy(operator);
        }
        nursingProjectPlanMapper.batchInsertNursingProjectPlan(projectPlans);
    }
}
