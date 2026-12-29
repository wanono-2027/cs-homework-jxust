<template>
  <div class="not-found">
    <div class="code">404</div>
    <p>页面不存在或已被移除</p>
    <el-button type="primary" @click="$router.push('/dashboard')">返回工作台</el-button>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: #f4f6fb;
  color: #33415c;
}

.code {
  font-size: 88px;
  font-weight: 700;
  color: #2f5bea;
  letter-spacing: 4px;
}

p {
  margin: 0 0 10px;
  color: #6b7896;
}
</style>
