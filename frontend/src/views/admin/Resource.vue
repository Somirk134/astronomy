<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <button class="btn btn-primary" type="button" @click="openCreate">+ 添加资源</button>
    </div>

    <div class="card table-card">
      <table class="admin-table">
        <thead>
          <tr>
            <th>资源名称</th>
            <th>文件类型</th>
            <th>文件大小</th>
            <th>下载次数</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="6" class="td-loading">加载中...</td>
          </tr>
          <tr v-else-if="!list.length">
            <td colspan="6" class="td-empty">暂无资源</td>
          </tr>
          <tr v-for="row in list" :key="row.id">
            <td>
              <div class="resource-cell">
                <span class="file-icon"><LineIcon :name="fileIcon(row.fileType)" size="20" /></span>
                <div>
                  <div class="resource-title">{{ row.title }}</div>
                  <div class="resource-desc">{{ row.description }}</div>
                </div>
              </div>
            </td>
            <td>{{ row.fileType?.toUpperCase() || '-' }}</td>
            <td>{{ formatSize(row.fileSize) }}</td>
            <td>{{ row.downloadCount || 0 }}</td>
            <td><span class="tag" :class="row.status === 'PUBLISHED' ? 'tag-success' : 'tag-muted'">{{ row.status === 'PUBLISHED' ? '已发布' : '草稿' }}</span></td>
            <td class="td-actions">
              <button class="action-btn" type="button" @click="openEdit(row)">编辑</button>
              <a class="action-btn" :href="row.fileUrl" target="_blank" rel="noopener">下载</a>
              <button class="action-btn danger" type="button" @click="doDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <div class="modal-backdrop" v-if="showModal" @click.self="showModal = false">
      <div class="card modal-box">
        <div class="modal-header">
          <h3>{{ editing ? '编辑资源' : '添加资源' }}</h3>
          <button class="modal-close" type="button" aria-label="关闭" @click="showModal = false">
            <LineIcon name="close" size="18" />
          </button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="form-group">
            <label class="form-label">资源名称 *</label>
            <input class="form-control" v-model.trim="form.title" required />
          </div>
          <div class="form-group">
            <label class="form-label">文件 URL *</label>
            <FileUploadInput
              v-model="form.fileUrl"
              accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx"
              biz-type="resource"
              button-text="上传文件"
              success-message="资源文件上传成功"
              placeholder="文件链接"
              required
              @uploaded="applyUploadedFile"
            />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">原始文件名 *</label>
              <input class="form-control" v-model.trim="form.fileName" required placeholder="example.pdf" />
            </div>
            <div class="form-group">
              <label class="form-label">文件类型</label>
              <input class="form-control" v-model.trim="form.fileType" placeholder="pdf / docx / zip" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">描述</label>
            <textarea class="form-control" v-model.trim="form.description" rows="3" />
          </div>
          <div class="form-group">
            <label class="form-label">状态</label>
            <select class="form-control" v-model="form.status">
              <option value="PUBLISHED">已发布</option>
              <option value="DRAFT">草稿</option>
            </select>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-ghost" @click="showModal = false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? '保存中...' : '保存' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import FileUploadInput from '@/components/common/FileUploadInput.vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { resourceApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const page = ref(1)
const pageSize = 15
const total = ref(0)
const showModal = ref(false)
const editing = ref(null)
const form = ref(defaultForm())

const iconMap = {
  pdf: 'clipboard',
  doc: 'book',
  docx: 'book',
  ppt: 'image',
  pptx: 'image',
  xls: 'department',
  xlsx: 'department',
  zip: 'download'
}

function defaultForm() {
  return { title: '', fileUrl: '', fileName: '', fileType: '', fileSize: 0, description: '', status: 'PUBLISHED' }
}

function fileIcon(type) {
  return iconMap[type?.toLowerCase()] || 'clipboard'
}

function formatSize(bytes) {
  if (!bytes) return '-'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1048576) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / 1048576).toFixed(1)} MB`
}

function applyUploadedFile(fileInfo) {
  const originalName = fileInfo?.originalName || ''
  const dotIndex = originalName.lastIndexOf('.')
  const baseName = dotIndex > 0 ? originalName.slice(0, dotIndex) : originalName
  const extension = dotIndex > -1 ? originalName.slice(dotIndex + 1).toLowerCase() : ''

  form.value.fileName = originalName || form.value.fileName
  form.value.fileSize = fileInfo?.size || 0
  form.value.fileType = extension || form.value.fileType
  if (!form.value.title && baseName) {
    form.value.title = baseName
  }
}

async function loadList() {
  loading.value = true
  try {
    const res = await resourceApi.adminList({ page: page.value, size: pageSize })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || list.value.length
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  form.value = defaultForm()
  showModal.value = true
}

function openEdit(row) {
  editing.value = row
  form.value = { ...row }
  showModal.value = true
}

async function save() {
  saving.value = true
  try {
    if (editing.value) {
      await resourceApi.update(editing.value.id, form.value)
      toast.success('更新成功')
    } else {
      await resourceApi.create(form.value)
      toast.success('添加成功')
    }
    showModal.value = false
    loadList()
  } catch (error) {
    toast.error(error.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

async function doDelete(row) {
  if (!confirm(`确认删除「${row.title}」？`)) return
  try {
    await resourceApi.remove(row.id)
    toast.success('已删除')
    loadList()
  } catch (error) {
    toast.error(error.response?.data?.message || '删除失败')
  }
}

onMounted(loadList)
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.page-toolbar {
  display: flex;
  justify-content: flex-end;
}

.table-card {
  overflow: hidden;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
}

.admin-table th {
  padding: 0.75rem 1rem;
  text-align: left;
  font-size: 0.78rem;
  font-weight: 600;
  color: var(--color-text-muted);
  border-bottom: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.02);
}

.admin-table td {
  padding: 0.75rem 1rem;
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
}

.admin-table tr:hover td {
  background: rgba(255, 255, 255, 0.02);
}

.resource-cell {
  display: flex;
  align-items: center;
  gap: 0.65rem;
}

.file-icon {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  color: var(--color-primary);
  background: rgba(79, 142, 247, 0.08);
  border-radius: var(--radius-sm);
}

.resource-title {
  font-weight: 500;
  color: var(--color-text-primary);
}

.resource-desc {
  font-size: 0.75rem;
  color: var(--color-text-muted);
}

.td-loading,
.td-empty {
  text-align: center;
  color: var(--color-text-muted);
  padding: 3rem !important;
}

.td-actions {
  display: flex;
  gap: 0.4rem;
}

.action-btn {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  background: rgba(79, 142, 247, 0.1);
  border: 1px solid rgba(79, 142, 247, 0.2);
  color: var(--color-primary);
  font-size: 0.78rem;
  cursor: pointer;
  transition: all 0.2s ease;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
}

.action-btn.danger {
  background: rgba(248, 113, 113, 0.1);
  border-color: rgba(248, 113, 113, 0.2);
  color: var(--color-danger);
}

.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(4, 10, 24, 0.8);
  backdrop-filter: blur(8px);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
}

.modal-box {
  width: min(520px, 100%);
  max-height: 92vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid var(--color-border);
}

.modal-header h3 {
  font-size: 1rem;
}

.modal-close {
  color: var(--color-text-muted);
}

.modal-form {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.modal-footer {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 0.75rem;
}

@media (max-width: 720px) {
  .table-card {
    overflow-x: auto;
  }

  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
