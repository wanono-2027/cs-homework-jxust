<template>
  <div class="page" v-loading="loading">
    <div class="page-header">
      <div>
        <h2>{{ assignment.title || '作业批阅' }}</h2>
        <div class="subtitle">
          {{ assignment.courseName }} · {{ typeText(assignment.type) }} · 满分 {{ assignment.fullScore }} 分 ·
          截止 {{ formatDateTime(assignment.deadline) }}
        </div>
      </div>
      <el-button :icon="Back" @click="$router.back()">返回课程</el-button>
    </div>

    <div class="stat-grid">
      <stat-card title="应交人数" :value="assignment.studentCount || 0" suffix="人" icon="User" color="#2f5bea" />
      <stat-card title="已提交" :value="submissions.length" suffix="份" icon="Finished" color="#3b82f6" />
      <stat-card title="已批阅" :value="gradedCount" suffix="份" icon="Medal" color="#22c55e" />
      <stat-card title="平均分" :value="avgScore" suffix="分" icon="TrendCharts" color="#f59e0b" />
    </div>

    <div class="card">
      <div class="flex-between mb-12">
        <h3>作业要求</h3>
        <el-tag :type="statusMeta.type" size="small">{{ statusMeta.text }}</el-tag>
      </div>
      <div class="pre-wrap">{{ assignment.content }}</div>
    </div>

    <div class="card">
      <div class="flex-between mb-12">
        <h3>提交列表</h3>
        <el-input v-model="keyword" placeholder="搜索学生姓名 / 学号" clearable style="width: 240px">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>

      <el-table :data="filteredSubmissions" stripe>
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="studentNo" label="学号" width="145" />
        <el-table-column prop="clazzName" label="班级" min-width="150" />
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
        <el-table-column label="得分" width="110">
          <template #default="{ row }">
            <span v-if="row.score !== null" class="score">{{ row.score }}</span>
            <span v-else class="text-muted">未批阅</span>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评语" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">查看</el-button>
            <el-button link type="success" @click="openGrade(row)">
              {{ row.status === 'GRADED' ? '重新批阅' : '批阅' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!submissions.length" description="暂无学生提交" />
    </div>

    <el-dialog v-model="gradeVisible" title="作业批阅" width="520px" destroy-on-close>
      <div class="grade-student">
        <div>
          <strong>{{ current.studentName }}</strong>
          <span class="text-muted">（{{ current.studentNo }} · {{ current.clazzName }}）</span>
        </div>
        <el-tag :type="submissionStatus[current.status]?.type" size="small">
          {{ submissionStatus[current.status]?.text }}
        </el-tag>
      </div>
      <div class="grade-content">
        <div class="label">学生提交内容</div>
        <div class="pre-wrap box">{{ current.content }}</div>
        <div v-if="current.fileName" class="attachment">
          <el-icon><Paperclip /></el-icon>
          <a v-if="current.fileUrl" :href="current.fileUrl" target="_blank">{{ current.fileName }}</a>
          <span v-else>{{ current.fileName }}（示例数据，无实体文件）</span>
        </div>
      </div>
      <el-form :model="gradeForm" label-width="70px">
        <el-form-item label="得分">
          <el-input-number v-model="gradeForm.score" :min="0" :max="assignment.fullScore || 100" />
          <span class="text-muted" style="margin-left: 8px">满分 {{ assignment.fullScore }} 分</span>
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="gradeForm.comment" type="textarea" :rows="4"
                    placeholder="请给出针对性评语，帮助学生改进" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveGrade">提交批阅</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="提交详情" size="480px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="学生">
          {{ current.studentName }}（{{ current.studentNo }}）
        </el-descriptions-item>
        <el-descriptions-item label="班级">{{ current.clazzName }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(current.submitTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ submissionStatus[current.status]?.text }}
        </el-descriptions-item>
        <el-descriptions-item label="得分">
          {{ current.score === null ? '未批阅' : current.score + ' / ' + current.fullScore }}
        </el-descriptions-item>
        <el-descriptions-item label="评语">{{ current.comment || '暂无评语' }}</el-descriptions-item>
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
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Paperclip, Search } from '@element-plus/icons-vue'
import { assignmentApi, submissionApi } from '../../api'
import {
  assignmentStatus,
  assignmentType,
  formatDateTime,
  submissionStatus
} from '../../utils/format'
import StatCard from '../../components/StatCard.vue'

const route = useRoute()
const assignmentId = Number(route.params.id)
const loading = ref(false)
const saving = ref(false)
const assignment = ref({})
const submissions = ref([])
const keyword = ref('')
const gradeVisible = ref(false)
const detailVisible = ref(false)
const current = ref({})
const gradeForm = reactive({ score: 0, comment: '' })

const statusMeta = computed(() => assignmentStatus[assignment.value.status] || { text: '-', type: 'info' })
const gradedCount = computed(() => submissions.value.filter((item) => item.status === 'GRADED').length)
const avgScore = computed(() => {
  const scored = submissions.value.filter((item) => item.score !== null)
  if (!scored.length) return 0
  return Math.round((scored.reduce((sum, item) => sum + item.score, 0) / scored.length) * 10) / 10
})
const filteredSubmissions = computed(() => {
  const kw = keyword.value.trim()
  if (!kw) return submissions.value
  return submissions.value.filter(
    (item) => item.studentName.includes(kw) || (item.studentNo || '').includes(kw)
  )
})

function typeText(type) {
  return assignmentType[type] || type
}

async function load() {
  loading.value = true
  try {
    const [detail, list] = await Promise.all([
      assignmentApi.detail(assignmentId),
      submissionApi.listByAssignment(assignmentId)
    ])
    assignment.value = detail
    submissions.value = list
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
    ElMessage.success('批阅已保存')
    gradeVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
h3 {
  margin: 0;
  font-size: 16px;
}

.score {
  color: #16a34a;
  font-weight: 600;
  font-size: 16px;
}

.grade-student {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.grade-content .label,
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
  max-height: 180px;
  overflow: auto;
}

.attachment {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  margin: 10px 0;
  color: #475274;
}
</style>
