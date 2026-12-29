<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>通知公告</h2>
        <div class="subtitle">全校通知与课程通知，置顶通知优先展示</div>
      </div>
      <el-button v-if="canManage" type="primary" :icon="Plus" @click="openCreate">发布通知</el-button>
    </div>

    <div v-loading="loading">
      <el-empty v-if="!loading && !rows.length" description="暂无通知" />
      <div v-for="item in rows" :key="item.id" class="notice-card">
        <div class="notice-head">
          <div class="notice-title">
            <el-tag v-if="item.top === 1" type="danger" size="small" effect="dark">置顶</el-tag>
            <el-tag :type="item.scope === 'ALL' ? 'primary' : 'success'" size="small" effect="plain">
              {{ item.scope === 'ALL' ? '全校' : '课程' }}
            </el-tag>
            <span>{{ item.title }}</span>
          </div>
          <div v-if="canManage" class="notice-actions">
            <el-button v-if="canEdit(item)" link type="primary" @click="openEdit(item)">编辑</el-button>
            <el-button v-if="canEdit(item)" link type="danger" @click="remove(item)">删除</el-button>
          </div>
        </div>
        <div class="pre-wrap notice-content">{{ item.content }}</div>
        <div class="notice-foot">
          <span>{{ item.publisherName }}（{{ item.publisherRole }}）</span>
          <span>{{ item.courseName }}</span>
          <span>{{ formatDateTime(item.createTime) }}</span>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑通知' : '发布通知'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit />
        </el-form-item>
        <el-form-item label="范围" prop="scope">
          <el-radio-group v-model="form.scope" :disabled="isTeacher">
            <el-radio-button value="ALL">全校通知</el-radio-button>
            <el-radio-button value="COURSE">课程通知</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.scope === 'COURSE'" label="课程" prop="courseId">
          <el-select v-model="form.courseId" filterable placeholder="请选择课程" style="width: 100%">
            <el-option v-for="item in courses" :key="item.id" :label="`${item.name}（${item.code}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入通知内容" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.top" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { announcementApi, courseApi } from '../api'
import { useUserStore } from '../store/user'
import { formatDateTime } from '../utils/format'

const store = useUserStore()
const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const courses = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const canManage = computed(() => store.role === 'ADMIN' || store.role === 'TEACHER')
const isTeacher = computed(() => store.role === 'TEACHER')

const emptyForm = () => ({ id: null, title: '', scope: store.role === 'ADMIN' ? 'ALL' : 'COURSE', courseId: null, content: '', top: 0 })
const form = reactive(emptyForm())

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  scope: [{ required: true, message: '请选择范围', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }]
}

function canEdit(item) {
  return store.role === 'ADMIN' || item.publisherName === store.displayName
}

async function load() {
  loading.value = true
  try {
    rows.value = await announcementApi.list()
  } finally {
    loading.value = false
  }
}

async function openCreate() {
  Object.assign(form, emptyForm())
  if (store.role === 'ADMIN') {
    courses.value = await courseApi.list()
  } else {
    courses.value = await courseApi.mine()
  }
  dialogVisible.value = true
}

async function openEdit(item) {
  Object.assign(form, {
    id: item.id,
    title: item.title,
    scope: item.scope,
    courseId: item.courseId,
    content: item.content,
    top: item.top
  })
  courses.value = store.role === 'ADMIN' ? await courseApi.list() : await courseApi.mine()
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      title: form.title,
      content: form.content,
      scope: form.scope,
      courseId: form.scope === 'COURSE' ? form.courseId : null,
      top: form.top
    }
    if (form.id) {
      await announcementApi.update(form.id, payload)
      ElMessage.success('通知已更新')
    } else {
      await announcementApi.create(payload)
      ElMessage.success('通知已发布')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  await ElMessageBox.confirm(`确定删除通知「${item.title}」吗？`, '删除确认', { type: 'warning' })
  await announcementApi.remove(item.id)
  ElMessage.success('通知已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.notice-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px 22px;
  box-shadow: var(--card-shadow);
}

.notice-card + .notice-card {
  margin-top: 14px;
}

.notice-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  flex-wrap: wrap;
}

.notice-actions {
  flex-shrink: 0;
}

.notice-content {
  font-size: 14px;
  color: #475274;
}

.notice-foot {
  display: flex;
  gap: 18px;
  flex-wrap: wrap;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px dashed #e8edf6;
  color: #97a3ba;
  font-size: 12px;
}
</style>
