<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>个人中心</h2>
        <div class="subtitle">维护个人联系方式与登录密码</div>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="9">
        <div class="card profile-card">
          <el-avatar :size="72" class="avatar">{{ avatarText }}</el-avatar>
          <h3>{{ user.realName }}</h3>
          <el-tag :type="roleType" effect="light">{{ user.roleLabel }}</el-tag>
          <el-descriptions :column="1" class="mt-16">
            <el-descriptions-item label="登录账号">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item :label="user.role === 'STUDENT' ? '学号' : '工号'">
              {{ user.userNo || '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="user.clazzName" label="所属班级">{{ user.clazzName }}</el-descriptions-item>
            <el-descriptions-item v-if="user.majorName" label="所属专业">{{ user.majorName }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>

      <el-col :xs="24" :lg="15">
        <div class="card">
          <h3>基本信息</h3>
          <el-form :model="profileForm" label-width="90px" class="mt-16">
            <el-form-item label="姓名">
              <el-input v-model="profileForm.realName" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" placeholder="用于接收作业提醒" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profileForm.phone" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="card">
          <h3>修改密码</h3>
          <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="90px" class="mt-16">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirm">
              <el-input v-model="pwdForm.confirm" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingPwd" @click="changePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useUserStore } from '../store/user'

const store = useUserStore()
const user = computed(() => store.user || {})
const avatarText = computed(() => (user.value.realName ? user.value.realName.slice(-2) : '用户'))
const roleType = computed(() =>
  store.role === 'ADMIN' ? 'danger' : store.role === 'TEACHER' ? 'warning' : 'primary'
)

const profileForm = reactive({ realName: '', email: '', phone: '' })
const savingProfile = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const savingPwd = ref(false)
const pwdRef = ref()

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度需为 6-30 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function saveProfile() {
  if (!profileForm.realName.trim()) {
    ElMessage.warning('姓名不能为空')
    return
  }
  savingProfile.value = true
  try {
    const updated = await authApi.updateProfile({ ...profileForm })
    store.setUser(updated)
    ElMessage.success('个人信息已更新')
  } finally {
    savingProfile.value = false
  }
}

async function changePassword() {
  await pwdRef.value.validate()
  savingPwd.value = true
  try {
    await authApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请牢记新密码')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirm = ''
  } finally {
    savingPwd.value = false
  }
}

onMounted(async () => {
  const me = await store.refreshUser()
  profileForm.realName = me.realName
  profileForm.email = me.email || ''
  profileForm.phone = me.phone || ''
})
</script>

<style scoped>
h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.profile-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.avatar {
  background: linear-gradient(135deg, #2f5bea, #4f8bff);
  font-size: 22px;
  margin-bottom: 12px;
}

.profile-card h3 {
  margin-bottom: 8px;
  font-size: 19px;
}

.profile-card :deep(.el-descriptions) {
  width: 100%;
  text-align: left;
}
</style>
