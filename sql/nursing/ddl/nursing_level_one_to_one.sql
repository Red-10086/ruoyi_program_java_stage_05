-- 护理等级与护理计划一对一：同一计划只能绑定一个护理等级
-- 执行前须确认 nursing_level 中不存在重复的 lplan_id。
ALTER TABLE nursing_level
    ADD UNIQUE KEY uk_nursing_level_lplan_id (lplan_id);
