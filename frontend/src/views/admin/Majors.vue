<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>专业管理</h2>
        <div class="subtitle">维护学院开设的计算机类专业，专业下可继续维护班级</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增专业</el-button>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="code" label="专业代码" width="120" />
        <el-table-column prop="name" label="专业名称" min-width="170" />
        <el-table-column prop="college" label="所属学院" min-width="150" />
        <el-table-column prop="clazzCount" label="班级数" width="90" align="center" />
        <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
        <el-table-column prop="description" label="专业简介" min-width="240" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑专业' : '新增专业'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="专业代码" prop="code">
          <el-input v-model="form.code" placeholder="如 080901" />
        </el-form-item>
        <el-form-item label="专业名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属学院" prop="college">
          <el-input v-model="form.college" />
        </el-form-item>
        <el-form-item label="专业简介">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { majorApi } from '../../api'

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const emptyForm = () => ({ id: null, code: '', name: '', college: '', description: '' })
const form = reactive(emptyForm())

const rules = {
  code: [{ required: true, message: '请输入专业代码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  college: [{ required: true, message: '请输入所属学院', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = await majorApi.list()
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { code: form.code, name: form.name, college: form.college, description: form.description }
    if (form.id) {
      await majorApi.update(form.id, payload)
      ElMessage.success('专业信息已更新')
    } else {
      await majorApi.create(payload)
      ElMessage.success('专业已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除专业「${row.name}」吗？`, '删除确认', { type: 'warning' })
  await majorApi.remove(row.id)
  ElMessage.success('专业已删除')
  load()
}

onMounted(load)
</script>
