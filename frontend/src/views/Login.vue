<template>
  <div class="login-page">
    <div class="brand-panel">
      <div class="brand-inner">
        <div class="brand-logo">
          <el-icon :size="34"><Monitor /></el-icon>
          <span>计算机学科在线作业系统</span>
        </div>
        <h1>让作业发布、提交与批阅<br />在一个平台内高效完成</h1>
        <p class="brand-desc">
          面向高校计算机类专业的在线作业平台，覆盖管理员、教师、学生三类角色，
          支持专业与班级管理、课程教学班维护、作业发布、在线提交、批阅评分与成绩统计。
        </p>
        <ul class="feature-list">
          <li><el-icon><CircleCheck /></el-icon> 多专业、多班级、多课程的教学组织管理</li>
          <li><el-icon><CircleCheck /></el-icon> 作业发布、截止时间控制与迟交识别</li>
          <li><el-icon><CircleCheck /></el-icon> 在线批阅、评语反馈与成绩分布分析</li>
          <li><el-icon><CircleCheck /></el-icon> 响应式界面，支持电脑与移动端访问</li>
        </ul>
      </div>
    </div>

    <div class="form-panel">
      <div class="form-card">
        <h2>欢迎登录</h2>
        <p class="form-tip">请使用学院分配的账号登录，学生可自助注册</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="onSubmit">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" size="large" placeholder="请输入用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" size="large" type="password" show-password
                      placeholder="请输入密码" :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="onSubmit">
            登 录
          </el-button>
        </el-form>

        <div class="demo-accounts">
          <div class="demo-title">演示账号（密码均为 123456）</div>
          <div class="demo-list">
            <el-tag v-for="item in demoAccounts" :key="item.username" class="demo-tag" effect="plain"
                    @click="fillDemo(item)">
              {{ item.label }}：{{ item.username }}
            </el-tag>
          </div>
        </div>

        <div class="form-footer">
          还没有账号？<router-link to="/register">学生自助注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const demoAccounts = [
  { label: '管理员', username: 'admin' },
  { label: '教师', username: 'teacher01' },
  { label: '学生', username: 'student11' }
]

function fillDemo(item) {
  form.username = item.username
  form.password = '123456'
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const user = await store.login({ ...form })
    ElMessage.success(`欢迎回来，${user.realName}`)
    router.push(route.query.redirect || '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: #f4f6fb;
}

.brand-panel {
  flex: 1.1;
  background: linear-gradient(140deg, #1b2b52 0%, #2f5bea 55%, #4f8bff 100%);
  color: #fff;
  display: flex;
  align-items: center;
  padding: 60px 64px;
}

.brand-inner {
  max-width: 520px;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 19px;
  font-weight: 600;
  letter-spacing: 1px;
}

.brand-inner h1 {
  font-size: 34px;
  line-height: 1.4;
  margin: 36px 0 18px;
  font-weight: 600;
}

.brand-desc {
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.9;
  font-size: 14px;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 30px 0 0;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.form-panel {
  flex: 0.9;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
}

.form-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 18px;
  padding: 38px 36px 30px;
  box-shadow: 0 18px 48px rgba(25, 42, 80, 0.12);
}

.form-card h2 {
  margin: 0;
  font-size: 26px;
}

.form-tip {
  color: #6b7896;
  font-size: 13px;
  margin: 8px 0 24px;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  letter-spacing: 4px;
}

.demo-accounts {
  margin-top: 26px;
  padding-top: 18px;
  border-top: 1px dashed #e3e9f4;
}

.demo-title {
  font-size: 12px;
  color: #8a97b1;
  margin-bottom: 10px;
}

.demo-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-tag {
  cursor: pointer;
}

.form-footer {
  margin-top: 22px;
  text-align: center;
  font-size: 13px;
  color: #6b7896;
}

@media (max-width: 960px) {
  .brand-panel {
    display: none;
  }

  .form-panel {
    flex: 1;
    background: linear-gradient(160deg, #1b2b52 0%, #2f5bea 100%);
  }
}
</style>
