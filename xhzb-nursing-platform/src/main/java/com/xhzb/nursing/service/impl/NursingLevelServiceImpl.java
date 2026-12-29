package com.xhzb.nursing.service.impl;

import java.math.BigDecimal;
import java.util.List;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.xhzb.nursing.mapper.NursingLevelMapper;
import com.xhzb.nursing.mapper.NursingPlanMapper;
import com.xhzb.nursing.domain.NursingLevel;
import com.xhzb.nursing.service.INursingLevelService;

/**
 * 护理等级Service业务层处理
 *
 * @author ruoyi
 * @date 2026-12-27
 */
@Service
public class NursingLevelServiceImpl implements INursingLevelService
{
    private static final BigDecimal MAX_FEE = new BigDecimal("99999999.99");

    @Autowired
    private NursingLevelMapper nursingLevelMapper;

    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    @Override
    public NursingLevel selectNursingLevelById(Long id)
    {
        return nursingLevelMapper.selectNursingLevelById(id);
    }

    @Override
    public List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel)
    {
        return nursingLevelMapper.selectNursingLevelList(nursingLevel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertNursingLevel(NursingLevel nursingLevel)
    {
        validate(nursingLevel, null);
        nursingLevel.setCreateTime(DateUtils.getNowDate());
        try
        {
            return nursingLevelMapper.insertNursingLevel(nursingLevel);
        }
        catch (DuplicateKeyException e)
        {
            throw new ServiceException("等级名称或护理计划已被占用，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNursingLevel(NursingLevel nursingLevel)
    {
        if (nursingLevel.getId() == null)
        {
            throw new ServiceException("护理等级编号不能为空");
        }
        if (nursingLevelMapper.selectNursingLevelById(nursingLevel.getId()) == null)
        {
            throw new ServiceException("护理等级不存在或已被删除");
        }
        validate(nursingLevel, nursingLevel.getId());
        nursingLevel.setUpdateTime(DateUtils.getNowDate());
        try
        {
            return nursingLevelMapper.updateNursingLevel(nursingLevel);
        }
        catch (DuplicateKeyException e)
        {
            throw new ServiceException("等级名称或护理计划已被占用，请刷新后重试");
        }
    }

    @Override
    public int deleteNursingLevelByIds(Long[] ids)
    {
        return nursingLevelMapper.deleteNursingLevelByIds(ids);
    }

    @Override
    public int deleteNursingLevelById(Long id)
    {
        return nursingLevelMapper.deleteNursingLevelById(id);
    }

    /**
     * 校验等级字段及一对一绑定。编辑时名称和计划唯一检查均排除当前等级。
     */
    private void validate(NursingLevel level, Long excludeId)
    {
        if (StringUtils.isBlank(level.getName()))
        {
            throw new ServiceException("护理等级名称不能为空");
        }
        level.setName(level.getName().trim());
        if (level.getName().length() > 50)
        {
            throw new ServiceException("护理等级名称不能超过50个字符");
        }
        if (nursingLevelMapper.countByName(level.getName(), excludeId) > 0)
        {
            throw new ServiceException("护理等级名称已存在");
        }
        if (level.getLplanId() == null)
        {
            throw new ServiceException("请选择护理计划");
        }
        if (nursingPlanMapper.selectNursingPlanById(level.getLplanId()) == null)
        {
            throw new ServiceException("所选护理计划不存在或已被删除");
        }
        if (nursingLevelMapper.countByPlanId(level.getLplanId(), excludeId) > 0)
        {
            throw new ServiceException("该护理计划已绑定其他护理等级，一个计划只能绑定一个等级");
        }
        if (level.getFee() == null)
        {
            throw new ServiceException("护理费用不能为空");
        }
        if (level.getFee().signum() < 0)
        {
            throw new ServiceException("护理费用不能小于0");
        }
        if (level.getFee().compareTo(MAX_FEE) > 0 || level.getFee().scale() > 2)
        {
            throw new ServiceException("护理费用最大为99999999.99，且最多保留两位小数");
        }
        if (level.getStatus() == null || (level.getStatus() != 0 && level.getStatus() != 1))
        {
            throw new ServiceException("状态只能为启用或禁用");
        }
        if (StringUtils.isBlank(level.getDescription()))
        {
            level.setDescription(null);
        }
        else
        {
            level.setDescription(level.getDescription().trim());
            if (level.getDescription().length() > 255)
            {
                throw new ServiceException("等级说明不能超过255个字符");
            }
        }
    }
}
