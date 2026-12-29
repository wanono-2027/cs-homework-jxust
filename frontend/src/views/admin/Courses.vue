<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>课程管理</h2>
        <div class="subtitle">维护课程信息、任课教师与授课班级，课程是作业发布的教学载体</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增课程</el-button>
    </div>

    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="课程名称 / 课程代码" clearable style="width: 220px"
                    @keyup.enter="load" />
        </el-form-item>
        <el-form-item label="学期">
          <el-input v-model="query.semester" placeholder="如 2026-2027-1" clearable style="width: 180px"
                    @keyup.enter="load" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="load">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column label="课程" min-width="220">
          <template #default="{ row }">
            <div class="course-name">{{ row.name }}</div>
            <div class="text-muted">{{ row.code }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="majorName" label="面向专业" min-width="150" />
        <el-table-column label="授课班级" min-width="200">
          <template #default="{ row }">
            <el-tag v-for="name in row.clazzNames" :key="name" size="small" effect="plain" class="clazz-tag">
              {{ name }}
            </el-tag>
            <span v-if="!row.clazzNames.length" class="text-muted">未设置</span>
          </template>
        </el-table-column>
        <el-table-column prop="credit" label="学分" width="72" align="center" />
        <el-table-column prop="hours" label="学时" width="72" align="center" />
        <el-table-column prop="studentCount" label="学生数" width="84" align="center" />
        <el-table-column prop="assignmentCount" label="作业数" width="84" align="center" />
        <el-table-column prop="semester" label="学期" width="130" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="showStudents(row)">学生</el-button>
            <el-button link type="primary" @click="$router.push(`/teacher/courses/${row.id}`)">作业</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="12">
          <el-col :xs="24" :sm="12">
            <el-form-item label="课程代码" prop="code">
              <el-input v-model="form.code" placeholder="如 CS2101" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="课程名称" prop="name">
              <el-input v-model="form.name" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="学分" prop="credit">
              <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="学时" prop="hours">
              <el-input-number v-model="form.hours" :min="8" :max="200" :step="8" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="学期" prop="semester">
              <el-input v-model="form.semester" placeholder="2026-2027-1" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="任课教师" prop="teacherId">
              <el-select v-model="form.teacherId" filterable placeholder="请选择教师" style="width: 100%">
                <el-option v-for="item in teachers" :key="item.id" :label="item.realName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="面向专业">
              <el-select v-model="form.majorId" placeholder="通识课程可不选" clearable style="width: 100%">
                <el-option v-for="item in majors" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="授课班级">
              <el-select v-model="form.clazzIds" multiple filterable collapse-tags placeholder="可选择多个班级"
                         style="width: 100%">
                <el-option v-for="item in clazzes" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="课程简介">
              <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="开课状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="开课"
                         inactive-text="停开" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawerVisible" title="课程学生名单" size="460px">
      <div class="text-muted mb-12">{{ currentCourse.name }} · 共 {{ students.length }} 人</div>
      <el-table :data="students" stripe>
        <el-table-column prop="userNo" label="学号" width="140" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="clazzName" label="班级" min-width="150" />
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { clazzApi, courseApi, majorApi, userApi } from '../../api'

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const majors = ref([])
const clazzes = ref([])
const teachers = ref([])
const query = reactive({ keyword: '', semester: '' })
const dialogVisible = ref(false)
const drawerVisible = ref(false)
const students = ref([])
const currentCourse = ref({})
const formRef = ref()
const emptyForm = () => ({
  id: null,
  code: '',
  name: '',
  credit: 3,
  hours: 48,
  semester: '2026-2027-1',
  teacherId: null,
  majorId: null,
  clazzIds: [],
  intro: '',
  status: 1
})
const form = reactive(emptyForm())

const rules = {
  code: [{ required: true, message: '请输入课程代码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  semester: [{ required: true, message: '请输入学期', trigger: 'blur' }],
  teacherId: [{ required: true, message: '请选择任课教师', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = await courseApi.list({
      keyword: query.keyword || undefined,
      semester: query.semester || undefined
    })
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  query.semester = ''
  load()
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    ...row,
    clazzIds: [...(row.clazzIds || [])]
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      code: form.code,
      name: form.name,
      credit: form.credit,
      hours: form.hours,
      semester: form.semester,
      teacherId: form.teacherId,
      majorId: form.majorId,
      intro: form.intro,
      status: form.status,
      clazzIds: form.clazzIds
    }
    if (form.id) {
      await courseApi.update(form.id, payload)
      ElMessage.success('课程信息已更新')
    } else {
      await courseApi.create(payload)
      ElMessage.success('课程已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function showStudents(row) {
  currentCourse.value = row
  drawerVisible.value = true
  students.value = await courseApi.students(row.id)
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除课程「${row.name}」吗？`, '删除确认', { type: 'warning' })
  await courseApi.remove(row.id)
  ElMessage.success('课程已删除')
  load()
}

onMounted(async () => {
  const [majorList, clazzList, teacherList] = await Promise.all([
    majorApi.list(),
    clazzApi.list(),
    userApi.options('TEACHER')
  ])
  majors.value = majorList
  clazzes.value = clazzList
  teachers.value = teacherList
  load()
})
</script>

<style scoped>
.course-name {
  font-weight: 600;
}

.clazz-tag {
  margin: 2px 4px 2px 0;
}
</style>
