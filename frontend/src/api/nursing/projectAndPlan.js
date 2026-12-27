import request from '@/utils/request'

// 查询护理计划和项目关联表列表
export function listProjectAndPlan(query) {
  return request({
    url: '/nursing/projectAndPlan/list',
    method: 'get',
    params: query
  })
}

// 查询护理计划和项目关联表详细
export function getProjectAndPlan(id) {
  return request({
    url: '/nursing/projectAndPlan/' + id,
    method: 'get'
  })
}

// 新增护理计划和项目关联表
export function addProjectAndPlan(data) {
  return request({
    url: '/nursing/projectAndPlan',
    method: 'post',
    data: data
  })
}

// 修改护理计划和项目关联表
export function updateProjectAndPlan(data) {
  return request({
    url: '/nursing/projectAndPlan',
    method: 'put',
    data: data
  })
}

// 删除护理计划和项目关联表
export function delProjectAndPlan(id) {
  return request({
    url: '/nursing/projectAndPlan/' + id,
    method: 'delete'
  })
}
