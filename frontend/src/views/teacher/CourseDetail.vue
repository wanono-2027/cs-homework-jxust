<template>
  <div class="page" v-loading="loading">
    <div class="page-header">
      <div>
        <h2>{{ course.name || '课程详情' }}</h2>
        <div class="subtitle">
          {{ course.code }} · {{ course.semester }} · {{ course.credit }} 学分 · {{ course.teacherName }}
        </div>
      </div>
      <div>
        <el-button :icon="Back" @click="$router.back()">返回</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreate">发布作业</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <stat-card title="选课学生" :value="course.studentCount || 0" suffix="人" icon="User" color="#2f5bea" />
      <stat-card title="作业数量" :value="assignments.length" suffix="个" icon="Document" color="#0ea5a4" />
      <stat-card title="待批改" :value="pendingTotal" suffix="份" icon="EditPen" color="#ef4444" />
      <stat-card title="授课班级" :value="(course.clazzNames || []).length" suffix="个" icon="School" color="#8b5cf6" />
    </div>

    <div class="card">
      <el-tabs v-model="tab">
        <el-tab-pane label="作业管理" name="assignments">
          <el-table :data="assignments" stripe>
            <el-table-column label="作业标题" min-width="260">
              <template #default="{ row }">
                <div class="title">{{ row.title }}</div>
                <div class="text-muted">{{ typeText(row.type) }} · 满分 {{ row.fullScore }} 分</div>
              </template>
            </el-table-column>
            <el-table-column label="截止时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.deadline) }}
                <el-tag v-if="isOverdue(row.deadline)" size="small" type="info" effect="plain">已截止</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="提交情况" width="140">
              <template #default="{ row }">
                <span class="submit-count">{{ row.submitCount }}</span> / {{ row.studentCount }}
                <div class="text-muted">已批 {{ row.gradedCount }}</div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="goGrade(row)">批阅</el-button>
                <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button v-if="row.status !== 'PUBLISHED'" link type="success" @click="publish(row)">发布</el-button>
                <el-button v-else link type="warning" @click="close(row)">截止</el-button>
                <el-button link type="danger" @click="remove(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!assignments.length" description="还没有作业，点击右上角发布作业" />
        </el-tab-pane>

        <el-tab-pane :label="`学生名单（${students.length}）`" name="students">
          <el-table :data="students" stripe>
            <el-table-column prop="userNo" label="学号" width="150" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="clazzName" label="班级" min-width="180" />
            <el-table-column prop="email" label="邮箱" min-width="200" />
            <el-table-column prop="phone" label="手机号" width="140" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="课程信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="课程代码">{{ course.code }}</el-descriptions-item>
            <el-descriptions-item label="课程名称">{{ course.name }}</el-descriptions-item>
            <el-descriptions-item label="任课教师">{{ course.teacherName }}</el-descriptions-item>
            <el-descriptions-item label="面向专业">{{ course.majorName }}</el-descriptions-item>
            <el-descriptions-item label="学分 / 学时">{{ course.credit }} / {{ course.hours }}</el-descriptions-item>
            <el-descriptions-item label="开课学期">{{ course.semester }}</el-descriptions-item>
            <el-descriptions-item label="授课班级" :span="2">
              <el-tag v-for="name in course.clazzNames" :key="name" size="small" effect="plain" class="clazz-tag">
                {{ name }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="课程简介" :span="2">{{ course.intro || '暂无' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑作业' : '发布作业'" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="12">
            <el-form-item label="作业类型">
              <el-select v-model="form.type" style="width: 100%">
                <el-option label="平时作业" value="HOMEWORK" />
                <el-option label="实验报告" value="EXPERIMENT" />
                <el-option label="编程作业" value="PROGRAM" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="满分" prop="fullScore">
              <el-input-number v-model="form.fullScore" :min="1" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="截止时间" prop="deadline">
              <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择截止时间"
                              value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="允许迟交">
              <el-switch v-model="form.allowLate" active-text="允许" inactive-text="不允许" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="作业要求" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请填写作业要求、提交格式与评分标准" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, Plus } from '@element-plus/icons-vue'
import { assignmentApi, courseApi } from '../../api'
import { assignmentStatus, assignmentType, formatDateTime, isOverdue } from '../../utils/format'
import StatCard from '../../components/StatCard.vue'

const route = useRoute()
const router = useRouter()
const courseId = Number(route.params.id)
const loading = ref(false)
const saving = ref(false)
const tab = ref('assignments')
const course = ref({})
const assignments = ref([])
const students = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const pendingTotal = computed(() =>
  assignments.value.reduce((sum, item) => sum + (item.submitCount - item.gradedCount), 0)
)

const emptyForm = () => ({
  id: null,
  courseId,
  title: '',
  type: 'HOMEWORK',
  fullScore: 100,
  allowLate: true,
  deadline: null,
  content: ''
})
const form = reactive(emptyForm())

const rules = {
  title: [{ required: true, message: '请输入作业标题', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }],
  content: [{ required: true, message: '请填写作业要求', trigger: 'blur' }]
}

function statusMeta(status) {
  return assignmentStatus[status] || { text: status, type: 'info' }
}

function typeText(type) {
  return assignmentType[type] || type
}

async function load() {
  loading.value = true
  try {
    const [courseData, assignmentData, studentData] = await Promise.all([
      courseApi.detail(courseId),
      assignmentApi.listByCourse(courseId),
      courseApi.students(courseId)
    ])
    course.value = courseData
    assignments.value = assignmentData
    students.value = studentData
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    courseId: row.courseId,
    title: row.title,
    type: row.type,
    fullScore: row.fullScore,
    allowLate: row.allowLate,
    deadline: row.deadline,
    content: row.content
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      courseId,
      title: form.title,
      content: form.content,
      type: form.type,
      fullScore: form.fullScore,
      allowLate: form.allowLate,
      deadline: form.deadline
    }
    if (form.id) {
      await assignmentApi.update(form.id, payload)
      ElMessage.success('作业已更新')
    } else {
      await assignmentApi.create(payload)
      ElMessage.success('作业已创建，请及时发布')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function publish(row) {
  await assignmentApi.publish(row.id)
  ElMessage.success('作业已发布')
  load()
}

async function close(row) {
  await ElMessageBox.confirm('截止后学生将无法再提交（允许迟交的作业仍可提交并标记迟交），确定截止吗？', '提示',
    { type: 'warning' })
  await assignmentApi.close(row.id)
  ElMessage.success('作业已截止')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`删除作业「${row.title}」将同时删除其提交记录，确定继续吗？`, '删除确认',
    { type: 'warning' })
  await assignmentApi.remove(row.id)
  ElMessage.success('作业已删除')
  load()
}

function goGrade(row) {
  router.push(`/teacher/assignments/${row.id}`)
}

onMounted(load)
</script>

<style scoped>
.title {
  font-weight: 600;
}

.submit-count {
  color: #2f5bea;
  font-weight: 600;
}

.clazz-tag {
  margin-right: 6px;
}
</style>
