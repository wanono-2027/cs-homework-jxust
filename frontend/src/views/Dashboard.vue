<template>
  <div class="page">
    <admin-dashboard v-if="store.role === 'ADMIN'" />
    <teacher-dashboard v-else-if="store.role === 'TEACHER'" />
    <student-dashboard v-else />
  </div>
</template>

<script setup>
import { useUserStore } from '../store/user'
import AdminDashboard from './dashboard/AdminDashboard.vue'
import TeacherDashboard from './dashboard/TeacherDashboard.vue'
import StudentDashboard from './dashboard/StudentDashboard.vue'

const store = useUserStore()
</script>
