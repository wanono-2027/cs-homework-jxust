<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>我的课程</h2>
        <div class="subtitle">共 {{ courses.length }} 门在修课程，作业会在「我的作业」中展示</div>
      </div>
      <div>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
        <el-button type="primary" @click="$router.push('/student/assignments')">查看作业</el-button>
      </div>
    </div>

    <el-empty v-if="!loading && !courses.length" description="暂无课程，请联系辅导员确认班级信息" />
    <div v-loading="loading" class="grid-cards">
      <div v-for="course in courses" :key="course.id" class="course-card">
        <div class="card-head">
          <div class="course-title">{{ course.name }}</div>
          <el-tag size="small" effect="plain">{{ course.semester }}</el-tag>
        </div>
        <div class="course-code">{{ course.code }} · {{ course.credit }} 学分</div>
        <p class="course-intro">{{ course.intro || '暂无课程简介' }}</p>
        <div class="teacher-line">
          <el-avatar :size="30" class="avatar">{{ course.teacherName?.slice(-2) }}</el-avatar>
          <div>
            <div class="teacher-name">{{ course.teacherName }}</div>
            <div class="text-muted">{{ course.majorName }}</div>
          </div>
        </div>
        <div class="course-footer">
          <span class="text-muted">{{ course.assignmentCount }} 个作业 · {{ course.studentCount }} 人</span>
          <el-button type="primary" link @click="$router.push('/student/assignments')">去完成作业 →</el-button>
        </div>
      </div>
    </div>

    <div class="card mt-16">
      <div class="flex-between mb-12">
        <h3>最近通知</h3>
        <el-button text type="primary" @click="$router.push('/announcements')">全部通知</el-button>
      </div>
      <el-timeline v-if="announcements.length">
        <el-timeline-item v-for="item in announcements.slice(0, 4)" :key="item.id"
                          :timestamp="formatDateTime(item.createTime)" placement="top">
          <div class="notice-title">
            <el-tag v-if="item.top === 1" type="danger" size="small" effect="plain">置顶</el-tag>
            {{ item.title }}
          </div>
          <div class="text-muted">{{ item.courseName }} · {{ item.publisherName }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无通知" :image-size="70" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { announcementApi, courseApi } from '../../api'
import { formatDateTime } from '../../utils/format'

const loading = ref(false)
const courses = ref([])
const announcements = ref([])

async function load() {
  loading.value = true
  try {
    const [courseList, noticeList] = await Promise.all([courseApi.mine(), announcementApi.list()])
    courses.value = courseList
    announcements.value = noticeList
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.course-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  box-shadow: var(--card-shadow);
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
}

.course-title {
  font-size: 17px;
  font-weight: 600;
}

.course-code {
  color: var(--muted);
  font-size: 12px;
}

.course-intro {
  margin: 0;
  color: #56617a;
  font-size: 13px;
  line-height: 1.7;
  height: 44px;
  overflow: hidden;
}

.teacher-line {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  background: #2f5bea;
  font-size: 12px;
}

.teacher-name {
  font-size: 13px;
  font-weight: 600;
}

.course-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px dashed #e8edf6;
  padding-top: 12px;
}

h3 {
  margin: 0;
  font-size: 16px;
}

.notice-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}
</style>
