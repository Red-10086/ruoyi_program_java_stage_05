-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划和项目关联表', '2000', '1', 'projectAndPlan', 'nursing/projectAndPlan/index', 1, 0, 'C', '0', '0', 'nursing:projectAndPlan:list', '#', 'admin', sysdate(), '', null, '护理计划和项目关联表菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划和项目关联表查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'nursing:projectAndPlan:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划和项目关联表新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'nursing:projectAndPlan:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划和项目关联表修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'nursing:projectAndPlan:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划和项目关联表删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'nursing:projectAndPlan:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划和项目关联表导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'nursing:projectAndPlan:export',       '#', 'admin', sysdate(), '', null, '');