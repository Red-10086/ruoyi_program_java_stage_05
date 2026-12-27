-- 护理计划表结构
create table `nursing_plan` (
  `id` bigint not null auto_increment comment '编号',
  `sort_no` int default null comment '排序号',
  `plan_name` varchar(255) character set utf8mb4 collate utf8mb4_0900_ai_ci not null default '' comment '名称',
  `status` tinyint not null default '0' comment '状态 0禁用 1启用',
  `create_time` datetime not null comment '创建时间',
  `update_time` datetime default null comment '更新时间',
  `create_by` bigint default null comment '创建人id',
  `update_by` bigint default null comment '更新人id',
  `remark` varchar(255) character set utf8mb4 collate utf8mb4_0900_ai_ci default null comment '备注',
  primary key (`id`) using btree,
  unique key `plan_name` (`plan_name`) using btree
) engine=innodb auto_increment=175 default charset=utf8mb4 collate=utf8mb4_0900_ai_ci row_format=dynamic comment='护理计划表';
