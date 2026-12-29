<template>
  <el-container class="layout">
    <el-aside v-if="!isMobile" :width="collapsed ? '64px' : '224px'" class="aside">
      <div class="logo" @click="$router.push('/dashboard')">
        <el-icon :size="26" color="#fff"><Monitor /></el-icon>
        <span v-show="!collapsed" class="logo-text">在线作业系统</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="collapsed"
        background-color="#182747"
        text-color="#c7d2e8"
        active-text-color="#ffffff"
        router
        class="menu"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-drawer v-model="drawerVisible" direction="ltr" size="240px" :with-header="false" class="mobile-drawer">
      <div class="logo drawer-logo">
        <el-icon :size="24" color="#fff"><Monitor /></el-icon>
        <span class="logo-text">在线作业系统</span>
      </div>
      <el-menu :default-active="$route.path" background-color="#182747" text-color="#c7d2e8"
               active-text-color="#ffffff" router @select="drawerVisible = false">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-drawer>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text class="collapse-btn" @click="toggleMenu">
            <el-icon :size="20"><Fold v-if="!isMobile && !collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag :type="roleTagType" effect="light" round class="role-tag">{{ store.roleLabel }}</el-tag>
          <el-dropdown @command="onCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">{{ avatarText }}</el-avatar>
              <span class="user-name">{{ store.displayName || '未登录' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'

const store = useUserStore()
const router = useRouter()
const collapsed = ref(false)
const isMobile = ref(window.innerWidth < 960)
const drawerVisible = ref(false)

const menus = computed(() => {
  const common = [{ path: '/dashboard', title: '工作台', icon: 'DataBoard' }]
  if (store.role === 'ADMIN') {
    return [
      ...common,
      { path: '/admin/users', title: '用户管理', icon: 'User' },
      { path: '/admin/majors', title: '专业管理', icon: 'Collection' },
      { path: '/admin/classes', title: '班级管理', icon: 'School' },
      { path: '/admin/courses', title: '课程管理', icon: 'Reading' },
      { path: '/announcements', title: '通知公告', icon: 'Bell' },
      { path: '/profile', title: '个人中心', icon: 'Setting' }
    ]
  }
  if (store.role === 'TEACHER') {
    return [
      ...common,
      { path: '/teacher/courses', title: '我的课程', icon: 'Reading' },
      { path: '/teacher/pending', title: '待批改作业', icon: 'EditPen' },
      { path: '/announcements', title: '通知公告', icon: 'Bell' },
      { path: '/profile', title: '个人中心', icon: 'Setting' }
    ]
  }
  return [
    ...common,
    { path: '/student/courses', title: '我的课程', icon: 'Reading' },
    { path: '/student/assignments', title: '我的作业', icon: 'Document' },
    { path: '/student/grades', title: '我的成绩', icon: 'Medal' },
    { path: '/announcements', title: '通知公告', icon: 'Bell' },
    { path: '/profile', title: '个人中心', icon: 'Setting' }
  ]
})

const avatarText = computed(() => (store.displayName ? store.displayName.slice(-2) : '用户'))
const roleTagType = computed(() => (store.role === 'ADMIN' ? 'danger' : store.role === 'TEACHER' ? 'warning' : 'primary'))

function toggleMenu() {
  if (isMobile.value) {
    drawerVisible.value = true
  } else {
    collapsed.value = !collapsed.value
  }
}

function onResize() {
  isMobile.value = window.innerWidth < 960
  if (!isMobile.value) drawerVisible.value = false
}

async function onCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  store.logout()
  router.push('/login')
}

onMounted(() => window.addEventListener('resize', onResize))
onBeforeUnmount(() => window.removeEventListener('resize', onResize))
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.aside {
  background: #182747;
  transition: width 0.2s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  color: #fff;
  font-weight: 600;
  letter-spacing: 1px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-text {
  white-space: nowrap;
  font-size: 15px;
}

.drawer-logo {
  background: #182747;
}

.menu {
  border-right: none;
}

.header {
  background: #fff;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 6px rgba(15, 30, 60, 0.06);
  z-index: 5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.collapse-btn {
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #33415c;
}

.avatar {
  background: #2f5bea;
  font-size: 12px;
}

.main {
  padding: 0;
  background: var(--bg);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .user-name {
    display: none;
  }

  .role-tag {
    display: none;
  }

  .header {
    padding: 0 12px;
  }
}
</style>
