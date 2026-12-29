<template>
  <div v-loading="loading">
    <div class="page-header">
      <div>
        <h2>管理员工作台</h2>
        <div class="subtitle">掌握全院教学组织与作业运行情况，快速进入各管理模块</div>
      </div>
      <div>
        <el-button type="primary" :icon="User" @click="$router.push('/admin/users')">用户管理</el-button>
        <el-button :icon="Reading" @click="$router.push('/admin/courses')">课程管理</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <stat-card title="学生人数" :value="data.studentCount" icon="UserFilled" color="#2f5bea" hint="覆盖全部专业与班级" />
      <stat-card title="教师人数" :value="data.teacherCount" icon="Avatar" color="#0ea5a4" hint="承担课程教学任务" />
      <stat-card title="专业 / 班级" :value="`${data.majorCount} / ${data.clazzCount}`" icon="School" color="#8b5cf6" />
      <stat-card title="课程数量" :value="data.courseCount" icon="Reading" color="#f59e0b" />
      <stat-card title="作业总数" :value="data.assignmentCount" icon="Document" color="#ef4444" />
      <stat-card title="提交记录" :value="data.submissionCount" icon="Finished" color="#3b82f6" :hint="`整体提交率 ${data.submissionRate}%`" />
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <div class="card">
          <div class="flex-between mb-12">
            <h3>各专业学生分布</h3>
            <span class="text-muted">单位：人</span>
          </div>
          <chart-box :option="majorOption" height="300px" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="10">
        <div class="card">
          <div class="flex-between mb-12">
            <h3>成绩分布</h3>
            <span class="text-muted">已批阅 {{ gradedTotal }} 份</span>
          </div>
          <chart-box :option="scoreOption" height="300px" />
        </div>
      </el-col>
    </el-row>

    <div class="card">
      <div class="flex-between mb-12">
        <h3>最近提交</h3>
        <el-button text type="primary" @click="$router.push('/announcements')">查看通知公告</el-button>
      </div>
      <el-table :data="data.recentSubmissions" stripe>
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="assignmentTitle" label="作业" min-width="220" show-overflow-tooltip />
        <el-table-column prop="courseName" label="课程" min-width="160" show-overflow-tooltip />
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
import { Reading, User } from '@element-plus/icons-vue'
import { statsApi } from '../../api'
import { formatDateTime } from '../../utils/format'
import StatCard from '../../components/StatCard.vue'
import ChartBox from '../../components/ChartBox.vue'

const loading = ref(false)
const data = ref({
  studentCount: 0,
  teacherCount: 0,
  majorCount: 0,
  clazzCount: 0,
  courseCount: 0,
  assignmentCount: 0,
  submissionCount: 0,
  submissionRate: 0,
  majorDistribution: [],
  scoreDistribution: [],
  recentSubmissions: []
})

const gradedTotal = computed(() =>
  data.value.scoreDistribution.reduce((sum, item) => sum + Number(item.value), 0)
)

const majorOption = computed(() => ({
  grid: { left: 30, right: 20, top: 30, bottom: 20, containLabel: true },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'category',
    data: data.value.majorDistribution.map((item) => item.name),
    axisLabel: { interval: 0, fontSize: 11, formatter: (v) => (v.length > 6 ? v.slice(0, 6) + '…' : v) }
  },
  yAxis: { type: 'value', minInterval: 1 },
  series: [
    {
      type: 'bar',
      barWidth: 34,
      data: data.value.majorDistribution.map((item) => item.value),
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: '#4f8bff' },
            { offset: 1, color: '#2f5bea' }
          ]
        }
      },
      label: { show: true, position: 'top', fontSize: 11 }
    }
  ]
}))

const scoreOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} 份 ({d}%)' },
  legend: { bottom: 0, icon: 'circle', textStyle: { fontSize: 11 } },
  series: [
    {
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '44%'],
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { fontSize: 11 },
      data: data.value.scoreDistribution.map((item) => ({ name: item.name, value: item.value })),
      color: ['#ef4444', '#f59e0b', '#3b82f6', '#0ea5a4', '#22c55e']
    }
  ]
}))

onMounted(async () => {
  loading.value = true
  try {
    data.value = await statsApi.admin()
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
</style>
