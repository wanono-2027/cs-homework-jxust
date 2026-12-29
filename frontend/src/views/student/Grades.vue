<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>我的成绩</h2>
        <div class="subtitle">共 {{ submissions.length }} 条提交记录，已批阅 {{ gradedList.length }} 条</div>
      </div>
      <el-input v-model="keyword" placeholder="搜索作业 / 课程" clearable style="width: 240px">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <div class="stat-grid">
      <stat-card title="平均分" :value="avgScore" suffix="分" icon="TrendCharts" color="#2f5bea" />
      <stat-card title="最高分" :value="maxScore" suffix="分" icon="Trophy" color="#f59e0b" />
      <stat-card title="已批阅" :value="gradedList.length" suffix="份" icon="Medal" color="#22c55e" />
      <stat-card title="待批阅" :value="submissions.length - gradedList.length" suffix="份" icon="AlarmClock"
                 color="#8b5cf6" />
    </div>

    <div class="card">
      <el-table :data="filtered" stripe>
        <el-table-column label="作业" min-width="260">
          <template #default="{ row }">
            <div class="title">{{ row.assignmentTitle }}</div>
            <div class="text-muted">{{ row.courseName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.submitTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="submissionStatus[row.status]?.type" size="small">
              {{ submissionStatus[row.status]?.text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="成绩" width="130">
          <template #default="{ row }">
            <template v-if="row.score !== null">
              <span class="score">{{ row.score }}</span>
              <span class="text-muted"> / {{ row.fullScore }}</span>
            </template>
            <span v-else class="text-muted">待批阅</span>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="教师评语" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">{{ row.comment || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!submissions.length" description="还没有提交记录，快去完成作业吧" />
    </div>

    <el-drawer v-model="detailVisible" title="成绩详情" size="460px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="作业">{{ current.assignmentTitle }}</el-descriptions-item>
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(current.submitTime) }}</el-descriptions-item>
        <el-descriptions-item label="批阅时间">{{ formatDateTime(current.gradeTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ submissionStatus[current.status]?.text }}</el-descriptions-item>
        <el-descriptions-item label="成绩">
          {{ current.score === null ? '待批阅' : current.score + ' / ' + current.fullScore }}
        </el-descriptions-item>
        <el-descriptions-item label="教师评语">{{ current.comment || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <div class="mt-16">
        <div class="label">我的提交</div>
        <div class="pre-wrap box">{{ current.content }}</div>
        <div v-if="current.fileName" class="file-name mt-12">
          <el-icon><Paperclip /></el-icon>{{ current.fileName }}
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Paperclip, Search } from '@element-plus/icons-vue'
import { submissionApi } from '../../api'
import { formatDateTime, submissionStatus } from '../../utils/format'
import StatCard from '../../components/StatCard.vue'

const submissions = ref([])
const keyword = ref('')
const detailVisible = ref(false)
const current = ref({})

const gradedList = computed(() => submissions.value.filter((item) => item.score !== null))
const avgScore = computed(() => {
  if (!gradedList.value.length) return 0
  const sum = gradedList.value.reduce((total, item) => total + item.score, 0)
  return Math.round((sum / gradedList.value.length) * 10) / 10
})
const maxScore = computed(() =>
  gradedList.value.length ? Math.max(...gradedList.value.map((item) => item.score)) : 0
)
const filtered = computed(() => {
  const kw = keyword.value.trim()
  if (!kw) return submissions.value
  return submissions.value.filter(
    (item) => item.assignmentTitle.includes(kw) || item.courseName.includes(kw)
  )
})

function showDetail(row) {
  current.value = row
  detailVisible.value = true
}

onMounted(async () => {
  submissions.value = await submissionApi.mine()
})
</script>

<style scoped>
.title {
  font-weight: 600;
  margin-bottom: 4px;
}

.score {
  color: #16a34a;
  font-size: 16px;
  font-weight: 600;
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
  max-height: 200px;
  overflow: auto;
}

.file-name {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #475274;
}
</style>
