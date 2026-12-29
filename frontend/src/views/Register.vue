<template>
  <div class="register-page">
    <div class="register-card">
      <div class="head">
        <el-icon :size="30" color="#2f5bea"><Monitor /></el-icon>
        <div>
          <h2>学生注册</h2>
          <p>注册后即可查看课程作业并在线提交</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-20 位字母或数字" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6-30 位" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="form.confirm" type="password" show-password placeholder="请再次输入密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="学号" prop="userNo">
          <el-input v-model="form.userNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="专业班级" prop="clazzId">
          <el-select v-model="form.clazzId" placeholder="请选择班级" filterable style="width: 100%">
            <el-option-group v-for="group in clazzGroups" :key="group.label" :label="group.label">
              <el-option v-for="item in group.options" :key="item.id" :label="item.name" :value="item.id" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="选填" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="选填" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="onSubmit">
          注册并登录
        </el-button>
      </el-form>

      <div class="footer">
        已有账号？<router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)
const options = ref({ majors: [], clazzes: [] })
const form = reactive({
  username: '',
  password: '',
  confirm: '',
  realName: '',
  userNo: '',
  clazzId: null,
  email: '',
  phone: ''
})

const clazzGroups = computed(() =>
  options.value.majors.map((major) => ({
    label: `${major.name}（${major.college}）`,
    options: options.value.clazzes.filter((clazz) => clazz.majorId === major.id)
  }))
)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度需为 3-20 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度需为 6-30 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  userNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  clazzId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const { confirm, ...payload } = form
    const user = await store.register(payload)
    ElMessage.success(`注册成功，欢迎你，${user.realName}`)
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  options.value = await authApi.registerOptions()
})
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
  background: linear-gradient(160deg, #eef3ff 0%, #f7f9fd 60%, #e9effc 100%);
}

.register-card {
  width: 100%;
  max-width: 560px;
  background: #fff;
  border-radius: 18px;
  padding: 34px 36px 26px;
  box-shadow: 0 18px 48px rgba(25, 42, 80, 0.12);
}

.head {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 24px;
}

.head h2 {
  margin: 0;
  font-size: 22px;
}

.head p {
  margin: 4px 0 0;
  color: #6b7896;
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
}

.footer {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: #6b7896;
}

@media (max-width: 600px) {
  .register-card {
    padding: 24px 18px;
  }
}
</style>
