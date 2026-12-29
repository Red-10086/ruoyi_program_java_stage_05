<template>
  <div class="app-container level-page">
    <el-form ref="queryRef" :model="queryParams" :inline="true" v-show="showSearch" label-width="55px" class="query-form">
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入等级名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
          <el-option
            v-for="dict in nursing_level_status"
            :key="dict.value"
            :label="dict.label"
            :value="Number(dict.value)"
          />
        </el-select>
      </el-form-item>
      <el-form-item class="query-actions">
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd" v-hasPermi="['nursing:level:add']">
        新增护理等级
      </el-button>
    </div>

    <el-table v-loading="loading" :data="levelList">
      <el-table-column type="index" label="序号" width="70" align="center" :index="indexMethod" />
      <el-table-column label="等级名称" prop="name" min-width="130" show-overflow-tooltip />
      <el-table-column label="护理计划" prop="planName" min-width="150" show-overflow-tooltip>
        <template #default="scope">{{ scope.row.planName || '计划已删除' }}</template>
      </el-table-column>
      <el-table-column label="护理费用（元）" prop="fee" width="130" align="right">
        <template #default="scope">{{ formatFee(scope.row.fee) }}</template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="90" align="center">
        <template #default="scope">
          <dict-tag :options="nursing_level_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="180" align="center">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['nursing:level:edit']">修改</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['nursing:level:remove']">删除</el-button>
          <el-button link :type="Number(scope.row.status) === 1 ? 'warning' : 'success'" @click="handleStatusChange(scope.row)" v-hasPermi="['nursing:level:edit']">
            {{ Number(scope.row.status) === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" v-model="open" width="560px" append-to-body destroy-on-close>
      <el-form ref="levelRef" :model="form" :rules="rules" label-width="100px" class="level-form">
        <el-form-item label="等级名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入等级名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="护理计划" prop="lplanId">
          <el-select
            v-model="form.lplanId"
            placeholder="请选择护理计划"
            clearable
            filterable
            :loading="planLoading"
            class="full-width"
          >
            <el-option
              v-for="plan in planOptions"
              :key="plan.id"
              :label="plan.planName"
              :value="plan.id"
              :disabled="Number(plan.status) !== 1 && plan.id !== form.lplanId"
            >
              <span>{{ plan.planName }}</span>
              <span v-if="Number(plan.status) !== 1" class="option-tip">（已禁用，当前绑定）</span>
            </el-option>
          </el-select>
          <div class="form-tip">一个护理计划只能绑定一个护理等级，已被其他等级绑定的计划不会显示。</div>
        </el-form-item>
        <el-form-item label="护理费用" prop="fee">
          <el-input-number
            v-model="form.fee"
            :min="0"
            :max="99999999.99"
            :precision="2"
            :step="100"
            controls-position="right"
            class="full-width"
            placeholder="请输入护理费用"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in nursing_level_status"
              :key="dict.value"
              :value="Number(dict.value)"
            >{{ dict.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="等级说明" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入等级说明"
            maxlength="255"
            show-word-limit
            resize="none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup name="Level">
import { listLevel, getLevel, delLevel, addLevel, updateLevel } from "@/api/nursing/level"
import { listPlanOptions } from "@/api/nursing/plan"

const { proxy } = getCurrentInstance()
const { nursing_level_status } = useDict('nursing_level_status')

const levelList = ref([])
const planOptions = ref([])
const open = ref(false)
const loading = ref(true)
const planLoading = ref(false)
const submitLoading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const title = ref("")

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: undefined,
    status: undefined
  },
  rules: {
    name: [
      { required: true, whitespace: true, message: "等级名称不能为空", trigger: "blur" },
      { max: 50, message: "等级名称不能超过50个字符", trigger: "blur" }
    ],
    lplanId: [
      { required: true, message: "请选择护理计划", trigger: "change" }
    ],
    fee: [
      { required: true, message: "护理费用不能为空", trigger: "change" }
    ],
    status: [
      { required: true, message: "状态不能为空", trigger: "change" }
    ],
    description: [
      { max: 255, message: "等级说明不能超过255个字符", trigger: "blur" }
    ]
  }
})

const { queryParams, form, rules } = toRefs(data)

function formatFee(value) {
  if (value === null || value === undefined || value === '') {
    return '0.00'
  }
  return Number(value).toFixed(2)
}

/** 查询护理等级列表 */
function getList() {
  loading.value = true
  listLevel(queryParams.value).then(response => {
    levelList.value = response.rows
    total.value = response.total
  }).finally(() => {
    loading.value = false
  })
}

/** 查询当前新增或编辑场景可选的计划 */
function getPlanOptions(levelId) {
  planLoading.value = true
  return listPlanOptions(levelId).then(response => {
    planOptions.value = response.data || []
  }).finally(() => {
    planLoading.value = false
  })
}

function cancel() {
  open.value = false
  reset()
}

function reset() {
  form.value = {
    id: undefined,
    name: undefined,
    lplanId: undefined,
    fee: undefined,
    status: 1,
    description: undefined,
    remark: undefined
  }
  planOptions.value = []
  proxy.resetForm("levelRef")
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

function indexMethod(index) {
  return (queryParams.value.pageNum - 1) * queryParams.value.pageSize + index + 1
}

function handleAdd() {
  reset()
  open.value = true
  title.value = "添加护理等级"
  getPlanOptions()
}

function handleUpdate(row) {
  reset()
  Promise.all([getLevel(row.id), getPlanOptions(row.id)]).then(([response]) => {
    form.value = response.data
    open.value = true
    title.value = "修改护理等级"
  })
}

function submitForm() {
  if (submitLoading.value) return
  submitLoading.value = true
  proxy.$refs["levelRef"].validate(valid => {
    if (!valid) {
      submitLoading.value = false
      return
    }
    const request = form.value.id != null ? updateLevel(form.value) : addLevel(form.value)
    request.then(() => {
      proxy.$modal.msgSuccess(form.value.id != null ? "修改成功" : "新增成功")
      open.value = false
      getList()
    }).finally(() => {
      submitLoading.value = false
    })
  })
}

/** 启用或禁用，提交完整字段以复用后端统一校验 */
function handleStatusChange(row) {
  const nextStatus = Number(row.status) === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  proxy.$modal.confirm(`是否确认${actionText}护理等级“${row.name}”？`).then(() => {
    return updateLevel({ ...row, status: nextStatus })
  }).then(() => {
    proxy.$modal.msgSuccess(`${actionText}成功`)
    getList()
  }).catch(() => {})
}

function handleDelete(row) {
  proxy.$modal.confirm(`是否确认删除护理等级“${row.name}”？删除后其护理计划可重新绑定。`).then(() => {
    return delLevel(row.id)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

getList()
</script>

<style scoped lang="scss">
.level-page {
  .query-form {
    padding-top: 8px;

    .el-input,
    .el-select {
      width: 240px;
    }
  }

  .query-actions {
    margin-left: 12px;
  }

  .table-toolbar {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 16px;
  }

  .level-form {
    padding-right: 20px;
  }

  .full-width {
    width: 100%;
  }

  .form-tip {
    width: 100%;
    margin-top: 4px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    line-height: 18px;
  }

  .option-tip {
    float: right;
    color: var(--el-text-color-secondary);
    font-size: 12px;
  }
}
</style>
