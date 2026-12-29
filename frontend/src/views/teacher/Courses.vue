<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>我的课程</h2>
        <div class="subtitle">共 {{ courses.length }} 门课程，点击卡片进入作业发布与批阅</div>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>

    <el-empty v-if="!loading && !courses.length" description="暂无授课课程，请联系管理员分配" />
    <div v-loading="loading" class="grid-cards">
      <div v-for="course in courses" :key="course.id" class="course-card" @click="goDetail(course.id)">
        <div class="card-head">
          <div class="course-title">{{ course.name }}</div>
          <el-tag size="small" effect="plain">{{ course.semester }}</el-tag>
        </div>
        <div class="course-code">{{ course.code }} · {{ course.credit }} 学分 · {{ course.hours }} 学时</div>
        <p class="course-intro">{{ course.intro || '暂无课程简介' }}</p>
        <div class="course-meta">
          <span><el-icon><User /></el-icon> {{ course.studentCount }} 名学生</span>
          <span><el-icon><Document /></el-icon> {{ course.assignmentCount }} 个作业</span>
        </div>
        <div class="course-clazz">
          <el-tag v-for="name in course.clazzNames" :key="name" size="small" type="info" effect="plain">
            {{ name }}
          </el-tag>
        </div>
        <div class="course-footer">
          <span class="text-muted">{{ course.majorName }}</span>
          <el-button type="primary" link>进入课程 →</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import { courseApi } from '../../api'

const router = useRouter()
const loading = ref(false)
const courses = ref([])

async function load() {
  loading.value = true
  try {
    courses.value = await courseApi.mine()
  } finally {
    loading.value = false
  }
}

function goDetail(id) {
  router.push(`/teacher/courses/${id}`)
}

onMounted(load)
</script>

<style scoped>
.course-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  box-shadow: var(--card-shadow);
  cursor: pointer;
  transition: transform 0.18s, box-shadow 0.18s;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 34px rgba(31, 42, 68, 0.14);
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
  line-height: 1.4;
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

.course-meta {
  display: flex;
  gap: 18px;
  color: #475274;
  font-size: 13px;
}

.course-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.course-clazz {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.course-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px dashed #e8edf6;
  padding-top: 12px;
  margin-top: 4px;
}
</style>
