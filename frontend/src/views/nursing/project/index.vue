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

    <el-table v-loading="loading" :data="projectList">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="名称" prop="name" min-width="120" show-overflow-tooltip />
      <el-table-column label="排序号" prop="orderNo" width="90" align="center" />
      <el-table-column label="单位" prop="unit" width="100" align="center" />
      <el-table-column label="价格（元）" prop="price" width="110" align="center" />
      <el-table-column label="图片" prop="image" width="90" align="center">
        <template #default="scope">
          <image-preview v-if="scope.row.image" :src="scope.row.image" :width="40" :height="40" />
        </template>
      </el-table-column>
      <el-table-column label="护理要求" prop="nursingRequirement" min-width="180" show-overflow-tooltip />
      <el-table-column label="创建时间" prop="createTime" width="180" align="center">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="90" align="center">
        <template #default="scope">
          <dict-tag :options="nursing_project_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['nursing:project:edit']">修改</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['nursing:project:remove']">删除</el-button>
          <el-button link type="primary" @click="handleStatusChange(scope.row)" v-hasPermi="['nursing:project:edit']">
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

    <el-dialog :title="title" v-model="open" width="600px" append-to-body destroy-on-close>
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
          <el-button type="primary" @click="submitForm">确 定</el-button>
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
  reset()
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
    form.value = response.data
    open.value = true
    title.value = "修改护理项目"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["projectRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateProject(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addProject(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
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
</style>
