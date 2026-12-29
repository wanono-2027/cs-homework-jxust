import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  registerOptions: () => http.get('/auth/register-options'),
  me: () => http.get('/auth/me'),
  updateProfile: (data) => http.put('/auth/profile', data),
  changePassword: (data) => http.put('/auth/password', data)
}

export const userApi = {
  page: (params) => http.get('/users', { params }),
  options: (role) => http.get('/users/options', { params: { role } }),
  create: (data) => http.post('/users', data),
  update: (id, data) => http.put(`/users/${id}`, data),
  resetPassword: (id) => http.put(`/users/${id}/reset-password`),
  toggleStatus: (id) => http.put(`/users/${id}/status`),
  remove: (id) => http.delete(`/users/${id}`)
}

export const majorApi = {
  list: () => http.get('/majors'),
  create: (data) => http.post('/majors', data),
  update: (id, data) => http.put(`/majors/${id}`, data),
  remove: (id) => http.delete(`/majors/${id}`)
}

export const clazzApi = {
  list: (majorId) => http.get('/classes', { params: { majorId } }),
  create: (data) => http.post('/classes', data),
  update: (id, data) => http.put(`/classes/${id}`, data),
  remove: (id) => http.delete(`/classes/${id}`)
}

export const courseApi = {
  list: (params) => http.get('/courses', { params }),
  mine: () => http.get('/courses/mine'),
  detail: (id) => http.get(`/courses/${id}`),
  students: (id) => http.get(`/courses/${id}/students`),
  create: (data) => http.post('/courses', data),
  update: (id, data) => http.put(`/courses/${id}`, data),
  remove: (id) => http.delete(`/courses/${id}`)
}

export const assignmentApi = {
  listByCourse: (courseId) => http.get('/assignments', { params: { courseId } }),
  mine: () => http.get('/assignments/mine'),
  detail: (id) => http.get(`/assignments/${id}`),
  create: (data) => http.post('/assignments', data),
  update: (id, data) => http.put(`/assignments/${id}`, data),
  publish: (id) => http.put(`/assignments/${id}/publish`),
  close: (id) => http.put(`/assignments/${id}/close`),
  remove: (id) => http.delete(`/assignments/${id}`)
}

export const submissionApi = {
  submit: (data) => http.post('/submissions', data),
  mine: () => http.get('/submissions/mine'),
  listByAssignment: (assignmentId) => http.get('/submissions', { params: { assignmentId } }),
  pending: () => http.get('/submissions/pending'),
  grade: (id, data) => http.put(`/submissions/${id}/grade`, data)
}

export const announcementApi = {
  list: () => http.get('/announcements'),
  create: (data) => http.post('/announcements', data),
  update: (id, data) => http.put(`/announcements/${id}`, data),
  remove: (id) => http.delete(`/announcements/${id}`)
}

export const statsApi = {
  admin: () => http.get('/stats/admin'),
  teacher: () => http.get('/stats/teacher'),
  student: () => http.get('/stats/student')
}

export const fileApi = {
  upload: (file) => {
    const form = new FormData()
    form.append('file', file)
    return http.post('/files', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  }
}
