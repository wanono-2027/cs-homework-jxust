<template>
  <div v-loading="loading">
    <div class="page-header">
      <div>
        <h2>教师工作台</h2>
        <div class="subtitle">查看本人课程的作业提交与批阅进度，及时反馈学生作业</div>
      </div>
      <div>
        <el-button type="primary" :icon="EditPen" @click="$router.push('/teacher/pending')">
          待批改（{{ data.pendingGrade }}）
        </el-button>
        <el-button :icon="Reading" @click="$router.push('/teacher/courses')">我的课程</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <stat-card title="授课课程" :value="data.courseCount" icon="Reading" color="#2f5bea" suffix="门" />
      <stat-card title="发布作业" :value="data.assignmentCount" icon="Document" color="#0ea5a4" suffix="个" />
      <stat-card title="收到提交" :value="data.submissionCount" icon="Finished" color="#8b5cf6" suffix="份" />
      <stat-card title="待批改" :value="data.pendingGrade" icon="EditPen" color="#ef4444" suffix="份" hint="请及时完成批阅" />
      <stat-card title="平均分" :value="data.avgScore" icon="TrendCharts" color="#f59e0b" suffix="分" />
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="15">
        <div class="card">
          <div class="flex-between mb-12">
            <h3>课程作业概况</h3>
            <span class="text-muted">点击课程可进入作业管理</span>
          </div>
          <el-table :data="data.courses" stripe @row-click="goCourse" class="clickable">
            <el-table-column prop="name" label="课程" min-width="160" show-overflow-tooltip />
            <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
            <el-table-column prop="assignmentCount" label="作业数" width="90" align="center" />
            <el-table-column label="待批改" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.pendingGrade > 0" type="danger" effect="light" size="small">{{ row.pendingGrade }}</el-tag>
                <span v-else class="text-muted">0</span>
              </template>
            </el-table-column>
            <el-table-column label="平均分" width="100" align="center">
              <template #default="{ row }">
                <span :class="row.avgScore >= 80 ? 'good' : row.avgScore >= 60 ? 'mid' : 'low'">
                  {{ row.avgScore || '-' }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :lg="9">
        <div class="card">
          <div class="flex-between mb-12">
            <h3>成绩分布</h3>
            <span class="text-muted">全部已批阅作业</span>
          </div>
          <chart-box :option="scoreOption" height="286px" />
        </div>
      </el-col>
    </el-row>

    <div class="card">
      <div class="flex-between mb-12">
        <h3>最近提交</h3>
        <el-button text type="primary" @click="$router.push('/teacher/pending')">前往批阅</el-button>
      </div>
      <el-table :data="data.recentSubmissions" stripe>
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="assignmentTitle" label="作业" min-width="220" show-overflow-tooltip />
        <el-table-column prop="courseName" label="课程" min-width="150" show-overflow-tooltip />
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.submitTime) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { EditPen, Reading } from '@element-plus/icons-vue'
import { statsApi } from '../../api'
import { formatDateTime } from '../../utils/format'
import StatCard from '../../components/StatCard.vue'
import ChartBox from '../../components/ChartBox.vue'

const router = useRouter()
const loading = ref(false)
const data = ref({
  courseCount: 0,
  assignmentCount: 0,
  submissionCount: 0,
  pendingGrade: 0,
  avgScore: 0,
  courses: [],
  scoreDistribution: [],
  recentSubmissions: []
})

const scoreOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 10, right: 16, top: 30, bottom: 10, containLabel: true },
  xAxis: {
    type: 'value',
    minInterval: 1,
    splitLine: { lineStyle: { type: 'dashed' } }
  },
  yAxis: {
    type: 'category',
    data: data.value.scoreDistribution.map((item) => item.name),
    axisLabel: { fontSize: 11 }
  },
  series: [
    {
      type: 'bar',
      barWidth: 18,
      data: data.value.scoreDistribution.map((item) => item.value),
      itemStyle: { borderRadius: [0, 9, 9, 0], color: '#2f5bea' },
      label: { show: true, position: 'right', fontSize: 11 }
    }
  ]
}))

function goCourse(row) {
  router.push(`/teacher/courses/${row.id}`)
}

onMounted(async () => {
  loading.value = true
  try {
    data.value = await statsApi.teacher()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.clickable :deep(tbody tr) {
  cursor: pointer;
}

.good {
  color: #16a34a;
  font-weight: 600;
}

.mid {
  color: #f59e0b;
  font-weight: 600;
}

.low {
  color: #dc2626;
  font-weight: 600;
}
</style>
