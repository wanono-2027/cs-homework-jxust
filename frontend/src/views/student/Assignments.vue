<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>我的作业</h2>
        <div class="subtitle">共 {{ assignments.length }} 个作业，待完成 {{ pendingCount }} 个</div>
      </div>
      <el-input v-model="keyword" placeholder="搜索作业 / 课程" clearable style="width: 240px">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <div class="filter-bar">
      <el-radio-group v-model="tab" @change="() => {}">
        <el-radio-button value="ALL">全部</el-radio-button>
        <el-radio-button value="PENDING">待完成</el-radio-button>
        <el-radio-button value="SUBMITTED">已提交</el-radio-button>
        <el-radio-button value="GRADED">已批阅</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="card">
      <el-table :data="filtered" stripe>
        <el-table-column label="作业" min-width="280">
          <template #default="{ row }">
            <div class="title">{{ row.title }}</div>
            <div class="text-muted">{{ row.courseName }} · {{ row.teacherName }} · {{ typeText(row.type) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="截止时间" width="200">
          <template #default="{ row }">
            <div>{{ formatDateTime(row.deadline) }}</div>
            <el-tag size="small" :type="isOverdue(row.deadline) ? 'info' : 'warning'" effect="plain">
              {{ remainText(row.deadline) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="!row.mySubmission" :type="isOverdue(row.deadline) ? 'danger' : 'primary'" size="small">
              {{ isOverdue(row.deadline) ? '已逾期未交' : '待完成' }}
            </el-tag>
            <el-tag v-else :type="submissionStatus[row.mySubmission.status]?.type" size="small">
              {{ submissionStatus[row.mySubmission.status]?.text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="成绩" width="110">
          <template #default="{ row }">
            <span v-if="row.mySubmission && row.mySubmission.score !== null" class="score">
              {{ row.mySubmission.score }}
            </span>
            <span v-else class="text-muted">-</span>
            <span class="text-muted"> / {{ row.fullScore }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="success" @click="openSubmit(row)">
              {{ row.mySubmission ? '查看/重交' : '提交作业' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !filtered.length" description="暂无符合条件的作业" />
    </div>

    <el-dialog v-model="submitVisible" :title="dialogTitle" width="640px" destroy-on-close>
      <div class="assign-head">
        <div>
          <div class="assign-title">{{ current.title }}</div>
          <div class="text-muted">
            {{ current.courseName }} · 满分 {{ current.fullScore }} 分 · 截止 {{ formatDateTime(current.deadline) }}
          </div>
        </div>
        <el-tag :type="isOverdue(current.deadline) ? 'info' : 'success'" size="small">
          {{ remainText(current.deadline) }}
        </el-tag>
      </div>
      <div class="label">作业要求</div>
      <div class="pre-wrap box">{{ current.content }}</div>

      <template v-if="current.mySubmission && current.mySubmission.status === 'GRADED'">
        <el-alert type="success" :closable="false" class="mt-12" show-icon>
          该作业已批阅完成，得分 {{ current.mySubmission.score }} 分，教师评语：{{ current.mySubmission.comment || '无' }}
        </el-alert>
        <div class="label mt-12">我的提交</div>
        <div class="pre-wrap box">{{ current.mySubmission.content }}</div>
      </template>

      <template v-else>
        <div class="label mt-12">我的作答</div>
        <el-input v-model="submitForm.content" type="textarea" :rows="6"
                  placeholder="请输入作业说明、实验结论或代码仓库地址等" />
        <div class="upload-line">
          <el-upload :show-file-list="false" :http-request="doUpload" :disabled="uploading">
            <el-button :icon="Upload" :loading="uploading">上传附件</el-button>
          </el-upload>
          <span v-if="submitForm.fileName" class="file-name">
            <el-icon><Paperclip /></el-icon>{{ submitForm.fileName }}
          </span>
          <span v-else class="text-muted">支持 PDF / ZIP / 图片，单个文件不超过 10MB</span>
        </div>
        <el-alert v-if="current.mySubmission" type="warning" :closable="false" show-icon class="mt-12"
                  title="已提交过该作业，重新提交将覆盖上一次内容（批阅后不可修改）" />
      </template>

      <template #footer>
        <el-button @click="submitVisible = false">关闭</el-button>
        <el-button v-if="!current.mySubmission || current.mySubmission.status !== 'GRADED'"
                   type="primary" :loading="saving" @click="submit">
          {{ current.mySubmission ? '重新提交' : '提交作业' }}
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="作业详情" size="480px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="作业">{{ current.title }}</el-descriptions-item>
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="教师">{{ current.teacherName }}</el-descriptions-item>
        <el-descriptions-item label="分值">{{ current.fullScore }} 分</el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDateTime(current.deadline) }}</el-descriptions-item>
        <el-descriptions-item label="提交状态">
          <el-tag v-if="!current.mySubmission" type="primary" size="small">待提交</el-tag>
          <el-tag v-else :type="submissionStatus[current.mySubmission.status]?.type" size="small">
            {{ submissionStatus[current.mySubmission.status]?.text }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="得分">
          {{ current.mySubmission && current.mySubmission.score !== null
            ? current.mySubmission.score + ' / ' + current.fullScore : '未批阅' }}
        </el-descriptions-item>
        <el-descriptions-item label="教师评语">{{ current.mySubmission?.comment || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <div class="mt-16">
        <div class="label">作业要求</div>
        <div class="pre-wrap box">{{ current.content }}</div>
      </div>
      <div v-if="current.mySubmission" class="mt-12">
        <div class="label">我的提交</div>
        <div class="pre-wrap box">{{ current.mySubmission.content }}</div>
        <div v-if="current.mySubmission.fileName" class="file-name mt-12">
          <el-icon><Paperclip /></el-icon>{{ current.mySubmission.fileName }}
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Paperclip, Search, Upload } from '@element-plus/icons-vue'
import { assignmentApi, fileApi, submissionApi } from '../../api'
import {
  assignmentType,
  formatDateTime,
  isOverdue,
  remainText,
  submissionStatus
} from '../../utils/format'

const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const assignments = ref([])
const keyword = ref('')
const tab = ref('ALL')
const submitVisible = ref(false)
const detailVisible = ref(false)
const current = ref({})
const submitForm = reactive({ content: '', fileName: '', fileUrl: '' })

const pendingCount = computed(() => assignments.value.filter((item) => !item.mySubmission).length)
const dialogTitle = computed(() => (current.value.mySubmission ? '查看 / 重新提交' : '提交作业'))

const filtered = computed(() => {
  const kw = keyword.value.trim()
  return assignments.value.filter((item) => {
    if (kw && !item.title.includes(kw) && !item.courseName.includes(kw)) return false
    if (tab.value === 'PENDING') return !item.mySubmission
    if (tab.value === 'SUBMITTED') return item.mySubmission && item.mySubmission.status !== 'GRADED'
    if (tab.value === 'GRADED') return item.mySubmission && item.mySubmission.status === 'GRADED'
    return true
  })
})

function typeText(type) {
  return assignmentType[type] || type
}

async function load() {
  loading.value = true
  try {
    assignments.value = await assignmentApi.mine()
  } finally {
    loading.value = false
  }
}

function openSubmit(row) {
  current.value = row
  if (row.mySubmission) {
    submitForm.content = row.mySubmission.content || ''
    submitForm.fileName = row.mySubmission.fileName || ''
    submitForm.fileUrl = row.mySubmission.fileUrl || ''
  } else {
    submitForm.content = ''
    submitForm.fileName = ''
    submitForm.fileUrl = ''
  }
  submitVisible.value = true
}

function openDetail(row) {
  current.value = row
  detailVisible.value = true
}

async function doUpload({ file }) {
  uploading.value = true
  try {
    const result = await fileApi.upload(file)
    submitForm.fileName = result.fileName
    submitForm.fileUrl = result.fileUrl
    ElMessage.success('附件上传成功')
  } finally {
    uploading.value = false
  }
}

async function submit() {
  if (!submitForm.content.trim()) {
    ElMessage.warning('请填写作业内容')
    return
  }
  saving.value = true
  try {
    await submissionApi.submit({
      assignmentId: current.value.id,
      content: submitForm.content,
      fileName: submitForm.fileName || null,
      fileUrl: submitForm.fileUrl || null
    })
    ElMessage.success('作业提交成功')
    submitVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.title {
  font-weight: 600;
  margin-bottom: 4px;
}

.score {
  color: #16a34a;
  font-weight: 600;
  font-size: 15px;
}

.assign-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.assign-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.label {
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 6px;
}

.box {
  background: #f7f9fd;
  border-radius: 10px;
  padding: 12px 14px;
  font-size: 13px;
  max-height: 160px;
  overflow: auto;
}

.upload-line {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.file-name {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #475274;
}
</style>
