import http from './http'

function cleanParams(params = {}) {
  return Object.fromEntries(
    Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
  )
}

function mapArticleParams(params = {}) {
  return cleanParams({
    ...params,
    type: params.type ?? params.articleType,
    keyword: params.keyword ?? params.title
  })
}

function mapActivityParams(params = {}) {
  return cleanParams({
    ...params,
    type: params.type ?? params.activityType,
    keyword: params.keyword ?? params.title
  })
}

function mapKeywordParams(params = {}) {
  return cleanParams({
    ...params,
    keyword: params.keyword ?? params.title
  })
}

function withData(data) {
  return { code: 200, message: 'success', data }
}

function boolToInt(value) {
  return value === true ? 1 : value === false ? 0 : value
}

function normalizeActivity(data = {}) {
  return {
    ...data,
    signupEnabled: boolToInt(data.signupEnabled)
  }
}

function normalizeWork(data = {}) {
  return {
    ...data,
    isRecommended: boolToInt(data.isRecommended)
  }
}

function normalizeAgree(data = {}) {
  return {
    ...data,
    agreePublicName: boolToInt(data.agreePublicName)
  }
}

export const authApi = {
  login: data => http.post('/admin/auth/login', data)
}

export const homeApi = {
  getData: () => http.get('/portal/home')
}

export const aboutApi = {
  detail: () => http.get('/portal/about'),
  adminDetail: () => http.get('/admin/site-config/about'),
  update: data => http.put('/admin/site-config/about', data)
}

export const bannerApi = {
  list: params => http.get('/admin/banners', { params: cleanParams(params) }).then(res => {
    const records = Array.isArray(res.data) ? res.data : (res.data?.records || [])
    return withData({ records, total: records.length, page: params?.page || 1, size: params?.size || records.length })
  }),
  create: data => http.post('/admin/banners', data),
  update: (id, data) => http.put(`/admin/banners/${id}`, data),
  remove: id => http.delete(`/admin/banners/${id}`),
  updateStatus: (id, status) => http.put(`/admin/banners/${id}`, { status })
}

export const articleApi = {
  list: params => http.get('/portal/articles', { params: mapArticleParams(params) }),
  detail: id => http.get(`/portal/articles/${id}`),
  adminList: params => http.get('/admin/articles', { params: mapArticleParams(params) }),
  adminDetail: id => http.get(`/admin/articles/${id}`),
  create: data => http.post('/admin/articles', data),
  update: (id, data) => http.put(`/admin/articles/${id}`, data),
  remove: id => http.delete(`/admin/articles/${id}`),
  publish: id => http.put(`/admin/articles/${id}`, { status: 'PUBLISHED' }),
  unpublish: id => http.put(`/admin/articles/${id}`, { status: 'DRAFT' })
}

export const articleCategoryApi = {
  list: params => http.get('/admin/article-categories', { params: cleanParams(params) }),
  create: data => http.post('/admin/article-categories', data),
  update: (id, data) => http.put(`/admin/article-categories/${id}`, data),
  remove: id => http.delete(`/admin/article-categories/${id}`)
}

export const activityApi = {
  list: params => http.get('/portal/activities', { params: mapActivityParams(params) }),
  detail: id => http.get(`/portal/activities/${id}`).then(res => withData(res.data?.activity || res.data)),
  signup: (id, data) => http.post(`/portal/activities/${id}/signup`, normalizeAgree(data)),
  getParticipants: id => http.get(`/portal/activities/${id}`).then(res => withData(res.data?.approvedNames || [])),
  adminList: params => http.get('/admin/activities', { params: mapActivityParams(params) }),
  adminDetail: id => http.get(`/admin/activities/${id}`),
  create: data => http.post('/admin/activities', normalizeActivity(data)),
  update: (id, data) => http.put(`/admin/activities/${id}`, normalizeActivity(data)),
  remove: id => http.delete(`/admin/activities/${id}`),
  publish: id => http.put(`/admin/activities/${id}`, { status: 'PUBLISHED' }),
  signupList: (id, params) => http.get(`/admin/activities/${id}/signups`, { params: cleanParams(params) }),
  auditSignup: (id, signupId, data) => {
    const action = data?.status === 'APPROVED' ? 'approve' : 'reject'
    return http.put(`/admin/activities/signups/${signupId}/${action}`, { remark: data?.auditRemark || data?.remark })
  }
}

export const activityMediaApi = {
  albums: activityId => http.get('/admin/activity-media/albums', { params: { activityId } }),
  createAlbum: data => http.post('/admin/activity-media/albums', data),
  updateAlbum: (id, data) => http.put(`/admin/activity-media/albums/${id}`, data),
  removeAlbum: id => http.delete(`/admin/activity-media/albums/${id}`),
  photos: params => http.get('/admin/activity-media/photos', { params: cleanParams(params) }),
  createPhoto: data => http.post('/admin/activity-media/photos', data),
  updatePhoto: (id, data) => http.put(`/admin/activity-media/photos/${id}`, data),
  removePhoto: id => http.delete(`/admin/activity-media/photos/${id}`)
}

export const workApi = {
  list: params => http.get('/portal/works', { params: mapKeywordParams(params) }),
  categories: () => http.get('/portal/works/categories'),
  adminList: params => http.get('/admin/works', { params: mapKeywordParams(params) }),
  adminDetail: id => http.get(`/admin/works/${id}`),
  create: data => http.post('/admin/works', normalizeWork(data)),
  update: (id, data) => http.put(`/admin/works/${id}`, normalizeWork(data)),
  remove: id => http.delete(`/admin/works/${id}`)
}

export const workCategoryApi = {
  list: () => http.get('/admin/work-categories'),
  create: data => http.post('/admin/work-categories', data),
  update: (id, data) => http.put(`/admin/work-categories/${id}`, data),
  remove: id => http.delete(`/admin/work-categories/${id}`)
}

export const teamMemberApi = {
  list: () => http.get('/portal/team-members'),
  adminList: params => http.get('/admin/team-members', { params: mapKeywordParams(params) }),
  adminDetail: id => http.get(`/admin/team-members/${id}`),
  create: data => http.post('/admin/team-members', data),
  update: (id, data) => http.put(`/admin/team-members/${id}`, data),
  remove: id => http.delete(`/admin/team-members/${id}`),
  updateStatus: (id, status) => http.put(`/admin/team-members/${id}`, { status })
}

export const recruitApi = {
  current: () => http.get('/portal/recruit/active').then(res => withData(res.data?.batch || null)),
  active: () => http.get('/portal/recruit/active'),
  signup: (id, data) => http.post('/portal/recruit/signup', normalizeAgree({ ...data, batchId: id })),
  getPublicNames: id => http.get('/portal/recruit/active').then(res => {
    const batch = res.data?.batch
    return withData(batch && String(batch.id) === String(id) ? (res.data?.approvedNames || []) : [])
  }),
  adminList: params => http.get('/admin/recruit/batches', { params: mapKeywordParams(params) }),
  adminDetail: id => http.get(`/admin/recruit/batches/${id}`),
  create: data => http.post('/admin/recruit/batches', data),
  update: (id, data) => http.put(`/admin/recruit/batches/${id}`, data),
  remove: id => http.delete(`/admin/recruit/batches/${id}`),
  signupList: (id, params) => http.get('/admin/recruit/signups', { params: cleanParams({ ...params, batchId: id }) }),
  auditSignup: (id, signupId, data) => {
    const action = data?.status === 'APPROVED' ? 'approve' : 'reject'
    return http.put(`/admin/recruit/signups/${signupId}/${action}`, { remark: data?.auditRemark || data?.remark })
  }
}

export const resourceApi = {
  list: params => http.get('/portal/resources', { params: mapKeywordParams(params) }),
  categories: () => http.get('/portal/resources/categories'),
  download: id => http.get(`/portal/resources/${id}/download`),
  adminList: params => http.get('/admin/resources', { params: mapKeywordParams(params) }),
  adminDetail: id => http.get(`/admin/resources/${id}`),
  create: data => http.post('/admin/resources', data),
  update: (id, data) => http.put(`/admin/resources/${id}`, data),
  remove: id => http.delete(`/admin/resources/${id}`)
}

export const resourceCategoryApi = {
  list: () => http.get('/admin/resource-categories'),
  create: data => http.post('/admin/resource-categories', data),
  update: (id, data) => http.put(`/admin/resource-categories/${id}`, data),
  remove: id => http.delete(`/admin/resource-categories/${id}`)
}

export const messageApi = {
  list: params => http.get('/portal/messages', { params: cleanParams(params) }),
  submit: data => http.post('/portal/messages', data),
  adminList: params => http.get('/admin/messages', {
    params: cleanParams({
      ...params,
      status: params?.status === 'APPROVED' ? 'PUBLISHED' : params?.status
    })
  }),
  reply: (id, data) => http.put(`/admin/messages/${id}/reply`, data),
  updateStatus: (id, status) => {
    const action = status === 'APPROVED' || status === 'PUBLISHED' ? 'approve' : 'reject'
    return http.put(`/admin/messages/${id}/${action}`)
  },
  remove: id => http.delete(`/admin/messages/${id}`)
}

export const observationApi = {
  list: params => http.get('/portal/observations', { params: mapKeywordParams(params) }),
  detail: id => http.get(`/portal/observations/${id}`),
  adminList: params => http.get('/admin/observations', { params: mapKeywordParams(params) }),
  adminDetail: id => http.get(`/admin/observations/${id}`),
  create: data => http.post('/admin/observations', data),
  update: (id, data) => http.put(`/admin/observations/${id}`, data),
  remove: id => http.delete(`/admin/observations/${id}`)
}

export const fileApi = {
  upload: (file, bizType = 'common') => {
    const form = new FormData()
    form.append('file', file)
    form.append('bizType', bizType)
    return http.post('/admin/files/upload', form)
  }
}

export const dashboardApi = {
  stats: () => http.get('/admin/dashboard')
}
