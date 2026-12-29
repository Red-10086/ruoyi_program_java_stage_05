<template>
  <div class="app-container project-page">
    <el-form ref="queryRef" :model="queryParams" :inline="true" label-width="55px" class="query-form">
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
          <el-option
            v-for="dict in nursing_project_status"
            :key="dict.value"
            :label="dict.label"
            :value="Number(dict.value)"
          />
        </el-select>
      </el-form-item>
      <el-form-item class="query-actions">
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" @click="handleQuery">搜索</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar">
      <el-button
        type="primary"
        @click="handleAdd"
        v-hasPermi="['nursing:project:add']"
      >新增护理项目</el-button>
    </div>

    <el-table v-loading="loading" :data="projectList" class="project-table">
      <el-table-column type="index" label="序号" width="65" align="center" :index="indexMethod" />
      <el-table-column label="名称" prop="name" width="105" show-overflow-tooltip />
      <el-table-column label="排序号" prop="orderNo" width="75" align="center" />
      <el-table-column label="单位" prop="unit" width="60" align="center" />
      <el-table-column label="价格（元）" prop="price" width="95" align="center" />
      <el-table-column label="图片" prop="image" width="70" align="center">
        <template #default="scope">
          <image-preview v-if="scope.row.image" :src="scope.row.image" :width="40" :height="40" />
        </template>
      </el-table-column>
      <el-table-column label="护理要求" prop="nursingRequirement" width="130" show-overflow-tooltip>
        <template #default="scope">
          <el-tooltip :content="scope.row.nursingRequirement || '无'" placement="top" :show-after="300">
            <span>{{ formatRequirement(scope.row.nursingRequirement) }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="165" align="center">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="70" align="center">
        <template #default="scope">
          <el-tag :type="Number(scope.row.status) === 1 ? 'success' : 'danger'" effect="light">
            {{ Number(scope.row.status) === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['nursing:project:edit']">修改</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['nursing:project:remove']">删除</el-button>
          <el-button link :type="Number(scope.row.status) === 1 ? 'warning' : 'success'" @click="handleStatusChange(scope.row)" v-hasPermi="['nursing:project:edit']">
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

    <el-dialog :title="title" v-model="open" width="600px" append-to-body destroy-on-close @closed="reset">
      <el-form ref="projectRef" :model="form" :rules="rules" label-width="100px" class="project-form">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入" maxlength="10" show-word-limit />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :max="99999999.99"
            :precision="2"
            :step="1"
            controls-position="right"
            class="price-input"
          />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" placeholder="请输入" maxlength="5" show-word-limit />
        </el-form-item>
        <el-form-item label="排序号" prop="orderNo">
          <el-input-number
            v-model="form.orderNo"
            :min="0"
            :max="999999999"
            :precision="0"
            :step="1"
            controls-position="right"
            class="order-input"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in nursing_project_status"
              :key="dict.value"
              :value="Number(dict.value)"
            >{{ dict.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <image-upload v-model="form.image" :limit="1" :file-size="5" :file-type="['png', 'jpg', 'jpeg']" />
        </el-form-item>
        <el-form-item label="护理要求" prop="nursingRequirement">
          <el-input
            v-model="form.nursingRequirement"
            type="textarea"
            :rows="3"
            placeholder="请输入"
            maxlength="50"
            show-word-limit
            resize="none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" :loading="submitting" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Project">
import { listProject, getProject, delProject, addProject, updateProject } from "@/api/nursing/project"

const { proxy } = getCurrentInstance()
const { nursing_project_status } = useDict('nursing_project_status')

const projectList = ref([])
const open = ref(false)
const loading = ref(true)
const submitting = ref(false)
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
      { required: true, message: "名称不能为空", trigger: "blur" },
      { max: 10, message: "名称不能超过10个字符", trigger: "blur" }
    ],
    price: [
      { required: true, message: "价格不能为空", trigger: "change" }
    ],
    unit: [
      { required: true, message: "单位不能为空", trigger: "blur" },
      { max: 5, message: "单位不能超过5个字符", trigger: "blur" }
    ],
    orderNo: [
      { required: true, message: "排序号不能为空", trigger: "change" }
    ],
    status: [
      { required: true, message: "状态不能为空", trigger: "change" }
    ],
    image: [
      { required: true, message: "图片不能为空", trigger: "change" }
    ],
    nursingRequirement: [
      { required: true, message: "护理要求不能为空", trigger: "blur" },
      { max: 50, message: "护理要求不能超过50个字符", trigger: "blur" }
    ]
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询护理项目列表 */
function getList() {
  loading.value = true
  listProject(queryParams.value).then(response => {
    projectList.value = response.rows
    total.value = response.total
  }).finally(() => {
    loading.value = false
  })
}

/** 取消按钮 */
function cancel() {
  open.value = false
}

/** 表单重置 */
function reset() {
  form.value = {
    id: undefined,
    name: undefined,
    orderNo: 1,
    unit: undefined,
    price: undefined,
    image: undefined,
    nursingRequirement: undefined,
    status: 1
  }
  proxy.resetForm("projectRef")
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

/** 护理要求最多展示五个字，悬浮可查看完整内容 */
function formatRequirement(value) {
  if (!value) return "无"
  return value.length > 5 ? `${value.slice(0, 5)}...` : value
}

/** 计算跨页连续序号 */
function indexMethod(index) {
  return (queryParams.value.pageNum - 1) * queryParams.value.pageSize + index + 1
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "新增护理项目"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  getProject(row.id).then(response => {
    form.value = {
      ...response.data,
      status: Number(response.data.status),
      orderNo: Number(response.data.orderNo),
      price: Number(response.data.price)
    }
    open.value = true
    title.value = "修改护理项目"
  })
}

/** 提交按钮 */
function submitForm() {
  if (submitting.value) return
  submitting.value = true
  proxy.$refs["projectRef"].validate(valid => {
    if (!valid) {
      submitting.value = false
      return
    }
    const editing = form.value.id != null
      const request = editing ? updateProject(form.value) : addProject(form.value)
      request.then(() => {
        proxy.$modal.msgSuccess(editing ? "修改成功" : "新增成功")
        open.value = false
        getList()
      }).finally(() => {
        submitting.value = false
      })
  })
}

/** 启用或禁用 */
function handleStatusChange(row) {
  const nextStatus = Number(row.status) === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '禁用'
  proxy.$modal.confirm(`是否确认${actionText}护理项目“${row.name}”？`).then(() => {
    return updateProject({ id: row.id, status: nextStatus })
  }).then(() => {
    proxy.$modal.msgSuccess(`${actionText}成功`)
    getList()
  }).catch(() => {})
}

/** 删除按钮操作 */
function handleDelete(row) {
  proxy.$modal.confirm(`是否确认删除护理项目“${row.name}”？`).then(() => {
    return delProject(row.id)
  }).then(() => {
    if (projectList.value.length === 1 && queryParams.value.pageNum > 1) {
      queryParams.value.pageNum--
    }
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

getList()
</script>

<style scoped lang="scss">
.project-page {
  .query-form {
    padding-top: 8px;

    .el-input,
    .el-select {
      width: 250px;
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

  .project-table {
    width: 100%;
  }

  .project-form {
    padding-right: 20px;

    .el-input,
    .el-textarea {
      width: 390px;
    }
  }

  .price-input {
    width: 180px !important;
  }

  .order-input {
    width: 150px !important;
  }
}
@media (max-width: 768px) {
  .project-page .query-form .el-input,
  .project-page .query-form .el-select {
    width: 210px;
  }
}
</style>
