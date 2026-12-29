<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <div class="subtitle">维护管理员、教师与学生账号，支持重置密码与账号启停</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
    </div>

    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 140px" @change="reload">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="学生" value="STUDENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="query.clazzId" placeholder="全部班级" clearable filterable style="width: 200px" @change="reload">
            <el-option v-for="item in clazzes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="用户名 / 姓名 / 学号" clearable style="width: 220px"
                    @keyup.enter="reload" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="roleType(row.role)" effect="light" size="small">{{ row.roleLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userNo" label="学号 / 工号" width="140" />
        <el-table-column prop="clazzName" label="班级" min-width="150">
          <template #default="{ row }">{{ row.clazzName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
                       :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" background
                       @current-change="load" @size-change="reload" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="Boolean(form.id)" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio-button value="ADMIN">管理员</el-radio-button>
            <el-radio-button value="TEACHER">教师</el-radio-button>
            <el-radio-button value="STUDENT">学生</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.role === 'STUDENT'" label="所属班级" prop="clazzId">
          <el-select v-model="form.clazzId" filterable placeholder="请选择班级" style="width: 100%">
            <el-option v-for="item in clazzes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="form.role === 'STUDENT' ? '学号' : '工号'">
          <el-input v-model="form.userNo" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="初始密码">
          <el-input v-model="form.password" placeholder="不填写则默认 123456" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="正常"
                     inactive-text="停用" />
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
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { clazzApi, userApi } from '../../api'
import { formatDateTime } from '../../utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const clazzes = ref([])
const query = reactive({ role: '', clazzId: null, keyword: '', page: 1, size: 10 })
const dialogVisible = ref(false)
const formRef = ref()
const emptyForm = () => ({
  id: null,
  username: '',
  realName: '',
  role: 'STUDENT',
  clazzId: null,
  userNo: '',
  email: '',
  phone: '',
  password: '',
  status: 1
})
const form = reactive(emptyForm())

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  clazzId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

function roleType(role) {
  return role === 'ADMIN' ? 'danger' : role === 'TEACHER' ? 'warning' : 'primary'
}

async function load() {
  loading.value = true
  try {
    const data = await userApi.page({
      role: query.role || undefined,
      clazzId: query.clazzId || undefined,
      keyword: query.keyword || undefined,
      page: query.page,
      size: query.size
    })
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  query.page = 1
  load()
}

function resetQuery() {
  query.role = ''
  query.clazzId = null
  query.keyword = ''
  reload()
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row, password: '', status: row.status })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      username: form.username,
      realName: form.realName,
      role: form.role,
      clazzId: form.role === 'STUDENT' ? form.clazzId : null,
      userNo: form.userNo,
      email: form.email,
      phone: form.phone,
      password: form.password,
      status: form.status
    }
    if (form.id) {
      await userApi.update(form.id, payload)
      ElMessage.success('用户信息已更新')
    } else {
      await userApi.create(payload)
      ElMessage.success('用户已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const updated = await userApi.toggleStatus(row.id)
  row.status = updated.status
  ElMessage.success(updated.status === 1 ? '账号已启用' : '账号已停用')
}

async function resetPassword(row) {
  await ElMessageBox.confirm(`确定将 ${row.realName} 的密码重置为 123456 吗？`, '重置密码', { type: 'warning' })
  await userApi.resetPassword(row.id)
  ElMessage.success('密码已重置为 123456')
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除用户 ${row.realName}（${row.username}）吗？`, '删除确认', { type: 'warning' })
  await userApi.remove(row.id)
  ElMessage.success('用户已删除')
  load()
}

onMounted(async () => {
  clazzes.value = await clazzApi.list()
  load()
})
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
