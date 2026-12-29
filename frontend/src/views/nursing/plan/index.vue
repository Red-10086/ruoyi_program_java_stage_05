<template>
  <div class="app-container plan-page">
    <el-form ref="queryRef" :model="queryParams" :inline="true" label-width="55px" class="query-form">
      <el-form-item label="名称" prop="planName">
        <el-input v-model="queryParams.planName" placeholder="请输入" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
          <el-option v-for="dict in nursing_plan_status" :key="dict.value" :label="dict.label" :value="Number(dict.value)" />
        </el-select>
      </el-form-item>
      <el-form-item class="query-actions">
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" @click="handleQuery">搜索</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd" v-hasPermi="['nursing:plan:add']">新增护理计划</el-button>
    </div>

    <el-table v-loading="loading" :data="planList" class="plan-table">
      <el-table-column type="index" label="序号" width="90" align="center" :index="indexMethod" />
      <el-table-column label="名称" prop="planName" min-width="220" show-overflow-tooltip />
      <el-table-column label="创建时间" prop="createTime" min-width="190" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="110" align="center">
        <template #default="scope">
          <el-tag :type="Number(scope.row.status) === 1 ? 'success' : 'danger'" effect="light">
            {{ Number(scope.row.status) === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="290" fixed="right" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['nursing:plan:edit']">修改</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['nursing:plan:remove']">删除</el-button>
          <el-button link type="primary" @click="handleView(scope.row)" v-hasPermi="['nursing:plan:query']">查看</el-button>
          <el-button link :type="Number(scope.row.status) === 1 ? 'warning' : 'success'" @click="handleStatusChange(scope.row)" v-hasPermi="['nursing:plan:edit']">
            {{ Number(scope.row.status) === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="1000px" append-to-body destroy-on-close class="plan-dialog" @closed="reset">
      <el-form ref="planRef" :model="form" :rules="rules" label-width="110px" class="plan-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="护理计划名称" prop="planName">
              <el-input v-model="form.planName" placeholder="请输入护理计划名称" maxlength="50" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sortNo">
              <el-input-number v-model="form.sortNo" :min="0" :max="999999" :precision="0" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" placeholder="请输入备注（选填）" maxlength="255" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="护理项目" required :error="projectError" class="project-plan-item">
          <div class="project-plan-content">
            <el-table :data="form.projectPlans" border empty-text="请添加至少一项护理项目">
              <el-table-column label="护理项目名称" min-width="190">
                <template #default="scope">
                  <el-select v-model="scope.row.projectId" placeholder="请选择护理项目" filterable @change="projectError = ''">
                    <el-option v-for="item in availableProjects(scope.row)" :key="item.value" :label="item.label" :value="Number(item.value)" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="期望服务时间" min-width="175">
                <template #default="scope">
                  <el-time-picker v-model="scope.row.executeTime" value-format="HH:mm:ss" format="HH:mm" placeholder="请选择时间" @change="projectError = ''" />
                </template>
              </el-table-column>
              <el-table-column label="执行周期" width="145">
                <template #default="scope">
                  <el-select v-model="scope.row.executeCycle" placeholder="请选择" @change="projectError = ''">
                    <el-option v-for="item in cycleOptions" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="执行频次" width="150">
                <template #default="scope">
                  <el-input-number v-model="scope.row.executeFrequency" :min="1" :max="99" :precision="0" controls-position="right" @change="projectError = ''" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="scope">
                  <el-button link type="danger" @click="removeProject(scope.$index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button class="add-project-button" @click="addProjectRow">＋ 添加护理项目</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="submitting" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog title="查看护理计划" v-model="viewOpen" width="850px" append-to-body destroy-on-close>
      <el-descriptions :column="2" border class="plan-detail">
        <el-descriptions-item label="护理计划名称">{{ detail.planName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="Number(detail.status) === 1 ? 'success' : 'danger'">{{ Number(detail.status) === 1 ? '启用' : '禁用' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="排序">{{ detail.sortNo }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ parseTime(detail.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <h4 class="detail-project-title">护理项目</h4>
      <el-table :data="detail.projectPlans || []" border empty-text="暂无护理项目">
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column label="护理项目名称" min-width="160">
          <template #default="scope">{{ projectName(scope.row) }}</template>
        </el-table-column>
        <el-table-column label="期望服务时间" prop="executeTime" width="140" align="center" />
        <el-table-column label="执行周期" width="110" align="center">
          <template #default="scope">{{ cycleLabel(scope.row.executeCycle) }}</template>
        </el-table-column>
        <el-table-column label="执行频次" width="110" align="center">
          <template #default="scope">{{ scope.row.executeFrequency }} 次</template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
      </el-table>
      <template #footer><el-button type="primary" @click="viewOpen = false">关 闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup name="Plan">
import { listPlan, getPlan, delPlan, addPlan, updatePlan } from "@/api/nursing/plan"
import { allProject } from "@/api/nursing/project"

const { proxy } = getCurrentInstance()
const { nursing_plan_status } = useDict('nursing_plan_status')
const planList = ref([])
const projectOptions = ref([])
const open = ref(false)
const viewOpen = ref(false)
const loading = ref(true)
const submitting = ref(false)
const total = ref(0)
const title = ref("")
const detail = ref({})
const projectError = ref("")
const cycleOptions = [{ label: '每日', value: 0 }, { label: '每周', value: 1 }, { label: '每月', value: 2 }]

const data = reactive({
  form: {},
  queryParams: { pageNum: 1, pageSize: 10, planName: undefined, status: undefined },
  rules: {
    planName: [{ required: true, message: "护理计划名称不能为空", trigger: "blur" }],
    status: [{ required: true, message: "护理计划状态不能为空", trigger: "change" }],
    sortNo: [{ required: true, message: "排序号不能为空", trigger: "change" }]
  }
})
const { queryParams, form, rules } = toRefs(data)

function getList() {
  loading.value = true
  listPlan(queryParams.value).then(response => {
    planList.value = response.rows
    total.value = response.total
  }).finally(() => { loading.value = false })
}

function loadProjects() {
  return allProject().then(response => { projectOptions.value = response.data || [] })
}

function reset() {
  form.value = { id: undefined, sortNo: 1, planName: undefined, status: 1, remark: undefined, projectPlans: [] }
  projectError.value = ""
  proxy.resetForm("planRef")
}

function cancel() { open.value = false }
function handleQuery() { queryParams.value.pageNum = 1; getList() }
function resetQuery() { proxy.resetForm("queryRef"); handleQuery() }
function indexMethod(index) { return (queryParams.value.pageNum - 1) * queryParams.value.pageSize + index + 1 }

function handleAdd() {
  reset()
  title.value = "新增护理计划"
  open.value = true
  loadProjects()
}

function handleUpdate(row) {
  reset()
  Promise.all([getPlan(row.id), loadProjects()]).then(([response]) => {
    form.value = normalizePlan(response.data)
    title.value = "修改护理计划"
    open.value = true
  })
}

function normalizePlan(plan) {
  return { ...plan, status: Number(plan.status), projectPlans: (plan.projectPlans || []).map(item => ({
    ...item, projectId: Number(item.projectId), executeCycle: Number(item.executeCycle), executeFrequency: Number(item.executeFrequency)
  })) }
}

function addProjectRow() {
  form.value.projectPlans.push({ projectId: undefined, executeTime: undefined, executeCycle: 0, executeFrequency: 1, remark: undefined })
  projectError.value = ""
}

function removeProject(index) { form.value.projectPlans.splice(index, 1); projectError.value = "" }
function availableProjects(row) {
  if (row.projectName && !projectOptions.value.some(item => Number(item.value) === Number(row.projectId))) {
    return [{ label: row.projectName, value: row.projectId }, ...projectOptions.value]
  }
  return projectOptions.value
}
function projectName(row) { return row.projectName || projectOptions.value.find(item => Number(item.value) === Number(row.projectId))?.label || `项目 ${row.projectId}` }
function cycleLabel(value) { return cycleOptions.find(item => item.value === Number(value))?.label || '-' }

function validateProjects() {
  const items = form.value.projectPlans
  if (!items.length) { projectError.value = "请添加至少一项护理项目"; return false }
  const ids = new Set()
  for (const item of items) {
    if (!item.projectId || !item.executeTime || item.executeCycle === undefined || !item.executeFrequency) {
      projectError.value = "请完整填写护理项目、服务时间、执行周期和频次"
      return false
    }
    if (ids.has(item.projectId)) { projectError.value = "同一个护理项目不能重复添加"; return false }
    ids.add(item.projectId)
  }
  projectError.value = ""
  return true
}

function submitForm() {
  proxy.$refs.planRef.validate(valid => {
    if (!valid || !validateProjects()) return
    submitting.value = true
    const request = form.value.id != null ? updatePlan(form.value) : addPlan(form.value)
    request.then(() => {
      proxy.$modal.msgSuccess(form.value.id != null ? "修改成功" : "新增成功")
      open.value = false
      getList()
    }).finally(() => { submitting.value = false })
  })
}

function handleView(row) {
  Promise.all([getPlan(row.id), loadProjects()]).then(([response]) => {
    detail.value = response.data || {}
    viewOpen.value = true
  })
}

function handleStatusChange(row) {
  const nextStatus = Number(row.status) === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  proxy.$modal.confirm(`是否确认${actionText}护理计划“${row.planName}”？`).then(() => getPlan(row.id)).then(response => {
    const plan = normalizePlan(response.data)
    plan.status = nextStatus
    return updatePlan(plan)
  }).then(() => { proxy.$modal.msgSuccess(`${actionText}成功`); getList() }).catch(() => {})
}

function handleDelete(row) {
  proxy.$modal.confirm(`是否确认删除护理计划“${row.planName}”？删除后其项目关联也会一并删除。`).then(() => delPlan(row.id)).then(() => {
    proxy.$modal.msgSuccess("删除成功")
    if (planList.value.length === 1 && queryParams.value.pageNum > 1) queryParams.value.pageNum--
    getList()
  }).catch(() => {})
}

getList()
</script>

<style scoped lang="scss">
.plan-page {
  .query-form { padding-top: 8px; }
  .query-form .el-input, .query-form .el-select { width: 250px; }
  .query-actions { margin-left: 12px; }
  .table-toolbar { display: flex; justify-content: flex-end; margin-bottom: 16px; }
  .plan-table { width: 100%; }
  .plan-form { padding: 4px 12px 0 0; }
  .plan-form .el-input-number { width: 100%; }
  .project-plan-item { margin-top: 8px; }
  .project-plan-content { width: 100%; }
  .project-plan-content .el-select, .project-plan-content .el-time-picker { width: 100%; }
  .add-project-button { width: 100%; margin-top: 12px; border-style: dashed; color: var(--el-color-primary); }
  .plan-detail { margin-bottom: 20px; }
  .detail-project-title { margin: 0 0 12px; font-size: 15px; }
}
:deep(.plan-dialog .el-dialog__body) { padding-top: 12px; }
@media (max-width: 768px) {
  .plan-page .query-form .el-input, .plan-page .query-form .el-select { width: 210px; }
}
</style>
