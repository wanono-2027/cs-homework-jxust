<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>班级管理</h2>
        <div class="subtitle">按专业维护行政班级，班级是学生归属与课程授课范围的基础</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增班级</el-button>
    </div>

    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="专业">
          <el-select v-model="majorId" placeholder="全部专业" clearable style="width: 220px" @change="load">
            <el-option v-for="item in majors" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="code" label="班级编号" width="120" />
        <el-table-column prop="name" label="班级名称" min-width="180" />
        <el-table-column prop="majorName" label="所属专业" min-width="160" />
        <el-table-column prop="grade" label="年级" width="90" align="center" />
        <el-table-column prop="counselor" label="辅导员" width="110" />
        <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑班级' : '新增班级'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="班级编号" prop="code">
          <el-input v-model="form.code" placeholder="如 CS221" />
        </el-form-item>
        <el-form-item label="班级名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="item in majors" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" placeholder="如 2022" />
        </el-form-item>
        <el-form-item label="辅导员">
          <el-input v-model="form.counselor" />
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
import { clazzApi, majorApi } from '../../api'

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const majors = ref([])
const majorId = ref(null)
const dialogVisible = ref(false)
const formRef = ref()
const emptyForm = () => ({ id: null, code: '', name: '', majorId: null, grade: '', counselor: '' })
const form = reactive(emptyForm())

const rules = {
  code: [{ required: true, message: '请输入班级编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  majorId: [{ required: true, message: '请选择专业', trigger: 'change' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = await clazzApi.list(majorId.value || undefined)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  form.majorId = majorId.value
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
    const payload = {
      code: form.code,
      name: form.name,
      majorId: form.majorId,
      grade: form.grade,
      counselor: form.counselor
    }
    if (form.id) {
      await clazzApi.update(form.id, payload)
      ElMessage.success('班级信息已更新')
    } else {
      await clazzApi.create(payload)
      ElMessage.success('班级已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除班级「${row.name}」吗？`, '删除确认', { type: 'warning' })
  await clazzApi.remove(row.id)
  ElMessage.success('班级已删除')
  load()
}

onMounted(async () => {
  majors.value = await majorApi.list()
  load()
})
</script>
