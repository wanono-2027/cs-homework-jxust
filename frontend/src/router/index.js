import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { public: true, title: '登录' } },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue'), meta: { public: true, title: '学生注册' } },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台' } },
      {
        path: 'admin/users',
        name: 'admin-users',
        component: () => import('../views/admin/Users.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/majors',
        name: 'admin-majors',
        component: () => import('../views/admin/Majors.vue'),
        meta: { title: '专业管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/classes',
        name: 'admin-classes',
        component: () => import('../views/admin/Classes.vue'),
        meta: { title: '班级管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/courses',
        name: 'admin-courses',
        component: () => import('../views/admin/Courses.vue'),
        meta: { title: '课程管理', roles: ['ADMIN'] }
      },
      {
        path: 'teacher/courses',
        name: 'teacher-courses',
        component: () => import('../views/teacher/Courses.vue'),
        meta: { title: '我的课程', roles: ['TEACHER'] }
      },
      {
        path: 'teacher/courses/:id',
        name: 'teacher-course-detail',
        component: () => import('../views/teacher/CourseDetail.vue'),
        meta: { title: '课程详情', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'teacher/assignments/:id',
        name: 'teacher-assignment-detail',
        component: () => import('../views/teacher/AssignmentSubmissions.vue'),
        meta: { title: '作业批阅', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'teacher/pending',
        name: 'teacher-pending',
        component: () => import('../views/teacher/Pending.vue'),
        meta: { title: '待批改作业', roles: ['TEACHER'] }
      },
      {
        path: 'student/courses',
        name: 'student-courses',
        component: () => import('../views/student/Courses.vue'),
        meta: { title: '我的课程', roles: ['STUDENT'] }
      },
      {
        path: 'student/assignments',
        name: 'student-assignments',
        component: () => import('../views/student/Assignments.vue'),
        meta: { title: '我的作业', roles: ['STUDENT'] }
      },
      {
        path: 'student/grades',
        name: 'student-grades',
        component: () => import('../views/student/Grades.vue'),
        meta: { title: '我的成绩', roles: ['STUDENT'] }
      },
      {
        path: 'announcements',
        name: 'announcements',
        component: () => import('../views/Announcements.vue'),
        meta: { title: '通知公告' }
      },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFound.vue'), meta: { public: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const store = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 计算机学科在线作业系统` : '计算机学科在线作业系统'
  if (to.meta.public) {
    if (store.isLogin && (to.name === 'login' || to.name === 'register')) {
      return '/dashboard'
    }
    return true
  }
  if (!store.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.roles && !to.meta.roles.includes(store.role)) {
    return '/dashboard'
  }
  return true
})

export default router
