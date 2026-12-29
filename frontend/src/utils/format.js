export const ROLE_HOME = {
  ADMIN: '/dashboard',
  TEACHER: '/dashboard',
  STUDENT: '/dashboard'
}

export const assignmentStatus = {
  DRAFT: { text: '草稿', type: 'info' },
  PUBLISHED: { text: '进行中', type: 'success' },
  CLOSED: { text: '已结束', type: 'warning' }
}

export const submissionStatus = {
  SUBMITTED: { text: '已提交', type: 'warning' },
  LATE: { text: '迟交', type: 'danger' },
  GRADED: { text: '已批阅', type: 'success' }
}

export const assignmentType = {
  HOMEWORK: '平时作业',
  EXPERIMENT: '实验报告',
  PROGRAM: '编程作业'
}

export function formatDateTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 10)
}

export function isOverdue(deadline) {
  if (!deadline) return false
  return new Date(deadline).getTime() < Date.now()
}

export function remainText(deadline) {
  if (!deadline) return '-'
  const diff = new Date(deadline).getTime() - Date.now()
  if (diff <= 0) return '已截止'
  const days = Math.floor(diff / 86400000)
  const hours = Math.floor((diff % 86400000) / 3600000)
  if (days > 0) return `剩余 ${days} 天 ${hours} 小时`
  return `剩余 ${hours} 小时`
}
