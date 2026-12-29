<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>待批改作业</h2>
        <div class="subtitle">共 {{ filtered.length }} 份待批阅提交，批阅后学生可立即查看成绩与评语</div>
      </div>
      <div>
        <el-input v-model="keyword" placeholder="搜索学生 / 作业 / 课程" clearable style="width: 240px">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="filtered" stripe>
        <el-table-column label="作业" min-width="240">
          <template #default="{ row }">
            <div class="title">{{ row.assignmentTitle }}</div>
            <div class="text-muted">{{ row.courseName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="学生" width="190">
          <template #default="{ row }">
            <div>{{ row.studentName }}</div>
            <div class="text-muted">{{ row.studentNo }} · {{ row.clazzName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.submitTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="submissionStatus[row.status]?.type" size="small">
              {{ submissionStatus[row.status]?.text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" @click="openGrade(row)">批阅</el-button>
            <el-button link type="primary" @click="showDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !filtered.length" description="太棒了，没有待批改的作业" />
    </div>

    <el-dialog v-model="gradeVisible" title="作业批阅" width="520px" destroy-on-close>
      <div class="grade-student">
        <div>
          <strong>{{ current.studentName }}</strong>
          <span class="text-muted">（{{ current.studentNo }} · {{ current.clazzName }}）</span>
        </div>
        <span class="text-muted">{{ current.courseName }} / {{ current.assignmentTitle }}</span>
      </div>
      <div class="label">学生提交内容</div>
      <div class="pre-wrap box">{{ current.content }}</div>
      <div v-if="current.fileName" class="attachment">
        <el-icon><Paperclip /></el-icon>
        <span>{{ current.fileName }}（示例数据，无实体文件）</span>
      </div>
      <el-form :model="gradeForm" label-width="70px" class="mt-12">
        <el-form-item label="得分">
          <el-input-number v-model="gradeForm.score" :min="0" :max="current.fullScore || 100" />
          <span class="text-muted" style="margin-left: 8px">满分 {{ current.fullScore }} 分</span>
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="gradeForm.comment" type="textarea" :rows="4" placeholder="请填写评语" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveGrade">提交批阅</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="提交详情" size="460px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="作业">{{ current.assignmentTitle }}</el-descriptions-item>
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="学生">
          {{ current.studentName }}（{{ current.studentNo }}）
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(current.submitTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ submissionStatus[current.status]?.text }}</el-descriptions-item>
        <el-descriptions-item label="得分">
          {{ current.score === null ? '未批阅' : current.score + ' / ' + current.fullScore }}
        </el-descriptions-item>
        <el-descriptions-item label="评语">{{ current.comment || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <div class="mt-16">
        <div class="label">提交内容</div>
        <div class="pre-wrap box">{{ current.content }}</div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Paperclip, Search } from '@element-plus/icons-vue'
import { submissionApi } from '../../api'
import { formatDateTime, submissionStatus } from '../../utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const keyword = ref('')
const gradeVisible = ref(false)
const detailVisible = ref(false)
const current = ref({})
const gradeForm = reactive({ score: 0, comment: '' })

const filtered = computed(() => {
  const kw = keyword.value.trim()
  if (!kw) return rows.value
  return rows.value.filter(
    (item) =>
      item.studentName.includes(kw) ||
      item.assignmentTitle.includes(kw) ||
      item.courseName.includes(kw)
  )
})

async function load() {
  loading.value = true
  try {
    rows.value = await submissionApi.pending()
  } finally {
    loading.value = false
  }
}

function openGrade(row) {
  current.value = row
  gradeForm.score = row.score === null ? 0 : row.score
  gradeForm.comment = row.comment || ''
  gradeVisible.value = true
}

function showDetail(row) {
  current.value = row
  detailVisible.value = true
}

async function saveGrade() {
  saving.value = true
  try {
    await submissionApi.grade(current.value.id, { score: gradeForm.score, comment: gradeForm.comment })
    ElMessage.success('批阅已提交')
    gradeVisible.value = false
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
}

.grade-student {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  gap: 10px;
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

.attachment {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  margin-top: 10px;
  color: #475274;
}
</style>
