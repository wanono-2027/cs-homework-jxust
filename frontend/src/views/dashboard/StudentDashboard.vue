<template>
  <div v-loading="loading">
    <div class="page-header">
      <div>
        <h2>我的学习面板</h2>
        <div class="subtitle">查看待完成作业与成绩反馈，合理安排学习计划</div>
      </div>
      <el-button type="primary" :icon="Document" @click="$router.push('/student/assignments')">
        去完成作业
      </el-button>
    </div>

    <div class="stat-grid">
      <stat-card title="在修课程" :value="data.courseCount" icon="Reading" color="#2f5bea" suffix="门" />
      <stat-card title="待完成作业" :value="data.pendingAssignment" icon="AlarmClock" color="#f59e0b" suffix="个" hint="请留意截止时间" />
      <stat-card title="已提交" :value="data.submittedCount" icon="Finished" color="#3b82f6" suffix="份" />
      <stat-card title="已批阅" :value="data.gradedCount" icon="Medal" color="#22c55e" suffix="份" />
      <stat-card title="平均成绩" :value="data.avgScore" icon="TrendCharts" color="#8b5cf6" suffix="分" />
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="13">
        <div class="card">
          <div class="flex-between mb-12">
            <h3>待完成作业</h3>
            <span class="text-muted">按截止时间排序</span>
          </div>
          <el-empty v-if="!data.upcomingAssignments.length" description="暂无待完成作业，继续保持" />
          <div v-for="item in data.upcomingAssignments" :key="item.id" class="task-item">
            <div class="task-main">
              <div class="task-title">{{ item.title }}</div>
              <div class="text-muted">
                {{ item.courseName }} · {{ item.teacherName }} · 满分 {{ item.fullScore }} 分
              </div>
            </div>
            <div class="task-side">
              <el-tag :type="isOverdue(item.deadline) ? 'danger' : 'warning'" effect="light" size="small">
                {{ isOverdue(item.deadline) ? '已截止' : remainText(item.deadline) }}
              </el-tag>
              <el-button type="primary" link @click="$router.push('/student/assignments')">去完成</el-button>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="11">
        <div class="card">
          <div class="flex-between mb-12">
            <h3>成绩趋势</h3>
            <span class="text-muted">按批阅时间顺序</span>
          </div>
          <chart-box v-if="data.scoreTrend.length" :option="trendOption" height="286px" />
          <el-empty v-else description="暂无已批阅成绩" />
        </div>
      </el-col>
    </el-row>

    <div class="card">
      <div class="flex-between mb-12">
        <h3>最近成绩反馈</h3>
        <el-button text type="primary" @click="$router.push('/student/grades')">查看全部成绩</el-button>
      </div>
      <el-table :data="recentGrades" stripe>
        <el-table-column prop="assignmentTitle" label="作业" min-width="220" show-overflow-tooltip />
        <el-table-column prop="courseName" label="课程" min-width="150" show-overflow-tooltip />
        <el-table-column label="得分" width="110">
          <template #default="{ row }">
            <span class="score">{{ row.score }}</span> / {{ row.fullScore }}
          </template>
        </el-table-column>
        <el-table-column label="批阅时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.gradeTime) }}</template>
        </el-table-column>
        <el-table-column prop="comment" label="教师评语" min-width="220" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { AlarmClock, Document } from '@element-plus/icons-vue'
import { statsApi, submissionApi } from '../../api'
import { formatDateTime, isOverdue, remainText } from '../../utils/format'
import StatCard from '../../components/StatCard.vue'
import ChartBox from '../../components/ChartBox.vue'

const loading = ref(false)
const data = ref({
  courseCount: 0,
  pendingAssignment: 0,
  submittedCount: 0,
  gradedCount: 0,
  avgScore: 0,
  scoreTrend: [],
  upcomingAssignments: []
})
const submissions = ref([])

const recentGrades = computed(() => submissions.value.filter((item) => item.score !== null).slice(0, 5))

const trendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    formatter: (params) => {
      const item = params[0]
      return `${item.name}<br/>得分：${item.value}`
    }
  },
  grid: { left: 12, right: 20, top: 30, bottom: 10, containLabel: true },
  xAxis: {
    type: 'category',
    data: data.value.scoreTrend.map((item, index) => `第${index + 1}次`),
    axisLabel: { fontSize: 11 }
  },
  yAxis: { type: 'value', max: 100, min: 0, splitLine: { lineStyle: { type: 'dashed' } } },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: data.value.scoreTrend.map((item) => item.value),
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(47, 91, 234, 0.32)' },
            { offset: 1, color: 'rgba(47, 91, 234, 0.02)' }
          ]
        }
      },
      lineStyle: { width: 3, color: '#2f5bea' },
      itemStyle: { color: '#2f5bea' }
    }
  ]
}))

onMounted(async () => {
  loading.value = true
  try {
    const [dashboard, mySubmissions] = await Promise.all([statsApi.student(), submissionApi.mine()])
    data.value = dashboard
    submissions.value = mySubmissions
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

.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px dashed #e6ecf6;
}

.task-item:last-child {
  border-bottom: none;
}

.task-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 6px;
}

.task-side {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.score {
  color: #2f5bea;
  font-weight: 600;
  font-size: 16px;
}

@media (max-width: 600px) {
  .task-item {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
