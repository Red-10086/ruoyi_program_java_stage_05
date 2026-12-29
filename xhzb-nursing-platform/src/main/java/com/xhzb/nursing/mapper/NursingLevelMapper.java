package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.xhzb.nursing.domain.NursingLevel;

/**
 * 护理等级Mapper接口
 * 
 * @author ruoyi
 * @date 2026-12-27
 */
public interface NursingLevelMapper 
{
    /**
     * 查询护理等级
     * 
     * @param id 护理等级主键
     * @return 护理等级
     */
    public NursingLevel selectNursingLevelById(Long id);

    /**
     * 查询护理等级列表
     * 
     * @param nursingLevel 护理等级
     * @return 护理等级集合
     */
    public List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel);

    /**
     * 新增护理等级
     * 
     * @param nursingLevel 护理等级
     * @return 结果
     */
    public int insertNursingLevel(NursingLevel nursingLevel);

    /**
     * 修改护理等级
     * 
     * @param nursingLevel 护理等级
     * @return 结果
     */
    public int updateNursingLevel(NursingLevel nursingLevel);

    /**
     * 删除护理等级
     * 
     * @param id 护理等级主键
     * @return 结果
     */
    public int deleteNursingLevelById(Long id);

    /**
     * 批量删除护理等级
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteNursingLevelByIds(Long[] ids);

    /**
     * 统计等级名称占用数量
     *
     * @param name 等级名称
     * @param excludeId 编辑时排除的等级ID
     * @return 占用数量
     */
    public int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 统计护理计划绑定数量，用于保证等级与计划一对一
     *
     * @param lplanId 护理计划ID
     * @param excludeId 编辑时排除的等级ID
     * @return 绑定数量
     */
    public int countByPlanId(@Param("lplanId") Long lplanId, @Param("excludeId") Long excludeId);
}
