-- 护理等级表结构
create table `nursing_level` (
  `id` bigint not null auto_increment comment '主键id',
  `name` varchar(50) character set utf8mb4 collate utf8mb4_0900_ai_ci not null comment '等级名称',
  `lplan_id` bigint not null comment '护理计划id',
  `fee` decimal(10,2) not null comment '护理费用',
  `status` tinyint(1) not null default '1' comment '状态（0：禁用，1：启用）',
  `description` varchar(255) character set utf8mb4 collate utf8mb4_0900_ai_ci default null comment '等级说明',
  `create_time` datetime not null default current_timestamp comment '创建时间',
  `create_by` bigint default null comment '创建人id',
  `update_by` bigint default null comment '更新人id',
  `remark` varchar(255) character set utf8mb4 collate utf8mb4_0900_ai_ci default null comment '备注',
  `update_time` datetime default current_timestamp on update current_timestamp comment '更新时间',
  primary key (`id`) using btree,
  unique key `name` (`name`) using btree,
  unique key `uk_nursing_level_lplan_id` (`lplan_id`) using btree
) engine=innodb auto_increment=100 default charset=utf8mb4 collate=utf8mb4_0900_ai_ci row_format=dynamic comment='护理等级表';
